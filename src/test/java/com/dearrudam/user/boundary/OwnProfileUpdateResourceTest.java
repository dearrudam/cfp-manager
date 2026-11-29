package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R7_1;
import static com.dearrudam.user.UserRequirement.Rn.R7_2;
import static com.dearrudam.user.UserRequirement.Rn.R7_3;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.user.UserRequirement.Rn;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class OwnProfileUpdateResourceTest {

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void updateOwnProfile(Rn requirement) {
        switch (requirement) {
            case R7_1 -> appliesOnlyProvidedFields();
            case R7_2 -> rejectsInvalidFieldValues();
            case R7_3 -> rejectsMissingAndInvalidTokens();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R7_1, R7_2, R7_3);
    }

    void appliesOnlyProvidedFields() {
        UserApi.registerSpeakerSucceeding("Original", "alice@example.com", "secret", "Original bio");
        var token = UserApi.loginSucceeding("alice@example.com", "secret");

        var nameOnly = UserApi.put("/api/users/me", UserApi.profileUpdateBody("Updated", null), token);
        var bioOnly = UserApi.put("/api/users/me", UserApi.profileUpdateBody(null, "Updated bio"), token);

        assertThat(nameOnly.statusCode()).isEqualTo(200);
        assertThat(nameOnly.jsonPath().getString("name")).isEqualTo("Updated");
        assertThat(nameOnly.jsonPath().getString("bio")).isEqualTo("Original bio");
        assertThat(nameOnly.jsonPath().getString("email")).isEqualTo("alice@example.com");
        assertThat(bioOnly.statusCode()).isEqualTo(200);
        assertThat(bioOnly.jsonPath().getString("name")).isEqualTo("Updated");
        assertThat(bioOnly.jsonPath().getString("bio")).isEqualTo("Updated bio");
        assertThat(bioOnly.jsonPath().getString("createdAt")).isEqualTo(nameOnly.jsonPath().getString("createdAt"));
    }

    void rejectsInvalidFieldValues() {
        UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", "secret", null);
        var token = UserApi.loginSucceeding("alice@example.com", "secret");

        var response = UserApi.put("/api/users/me", UserApi.profileUpdateBody(" ", null), token);

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("field")).isEqualTo("name");
        assertThat(response.jsonPath().getString("error")).isNotBlank();
    }

    void rejectsMissingAndInvalidTokens() {
        var body = UserApi.profileUpdateBody("Updated", null);
        var missing = UserApi.put("/api/users/me", body);
        var invalid = UserApi.put("/api/users/me", body, "invalid-token");

        assertThat(missing.statusCode()).isEqualTo(401);
        assertThat(missing.jsonPath().getString("error")).isEqualTo("unauthorized");
        assertThat(invalid.statusCode()).isEqualTo(401);
        assertThat(invalid.jsonPath().getString("error")).isEqualTo("unauthorized");
    }
}
