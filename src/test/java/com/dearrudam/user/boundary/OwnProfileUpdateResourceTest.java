package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R7_1;
import static com.dearrudam.user.UserRequirement.Rn.R7_2;
import static com.dearrudam.user.UserRequirement.Rn.R7_3;
import static com.dearrudam.user.UserRequirement.Rn.R7_4;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.user.UserRequirement.Rn;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Map;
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
            case R7_4 -> rejectsUpdatesWithoutMutableFields();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R7_1, R7_2, R7_3, R7_4);
    }

    void appliesOnlyProvidedFields() {
        UserApi.registerSpeakerSucceeding("Original", "alice@example.com", UserApi.VALID_PASSWORD, "Original bio");
        var token = UserApi.loginSucceeding("alice@example.com", UserApi.VALID_PASSWORD);

        var nameOnly = UserApi.put(UserApi.USERS_PATH + "/me", UserApi.profileUpdateBody("Updated", null), token);
        var bioOnly = UserApi.put(UserApi.USERS_PATH + "/me", UserApi.profileUpdateBody(null, "Updated bio"), token);

        assertThat(nameOnly.statusCode()).isEqualTo(200);
        assertThat(nameOnly.jsonPath().getString("name")).isEqualTo("Updated");
        assertThat(nameOnly.jsonPath().getString("bio")).isEqualTo("Original bio");
        assertThat(nameOnly.jsonPath().getString("email")).isEqualTo("alice@example.com");
        assertThat(bioOnly.statusCode()).isEqualTo(200);
        assertThat(bioOnly.jsonPath().getString("name")).isEqualTo("Updated");
        assertThat(bioOnly.jsonPath().getString("bio")).isEqualTo("Updated bio");
        assertThat(bioOnly.jsonPath().getMap("$").keySet()).containsExactlyInAnyOrder("id", "name", "email", "roles", "bio");
    }

    void rejectsInvalidFieldValues() {
        UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", UserApi.VALID_PASSWORD, null);
        var token = UserApi.loginSucceeding("alice@example.com", UserApi.VALID_PASSWORD);
        var invalidUpdates = List.of(
                Map.entry(UserApi.profileUpdateBody(" ", null), "name"),
                Map.entry(UserApi.profileUpdateBody("a".repeat(256), null), "name"),
                Map.entry(UserApi.profileUpdateBody(null, " "), "bio"),
                Map.entry(UserApi.profileUpdateBody(null, "a".repeat(1001)), "bio"));

        invalidUpdates.forEach(invalid -> assertUpdateRejected(invalid.getKey(), invalid.getValue(), token));
    }

    void rejectsMissingAndInvalidTokens() {
        var body = UserApi.profileUpdateBody("Updated", null);
        var missing = UserApi.put(UserApi.USERS_PATH + "/me", body);
        var invalid = UserApi.put(UserApi.USERS_PATH + "/me", body, "invalid-token");

        assertThat(missing.statusCode()).isEqualTo(401);
        assertThat(missing.jsonPath().getString("error")).isEqualTo("unauthorized");
        assertThat(invalid.statusCode()).isEqualTo(401);
        assertThat(invalid.jsonPath().getString("error")).isEqualTo("unauthorized");
    }

    void rejectsUpdatesWithoutMutableFields() {
        UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", UserApi.VALID_PASSWORD, null);
        var token = UserApi.loginSucceeding("alice@example.com", UserApi.VALID_PASSWORD);
        var empty = UserApi.put(UserApi.USERS_PATH + "/me", UserApi.profileUpdateBody(null, null), token);
        var explicitNulls = UserApi.put(UserApi.USERS_PATH + "/me", UserApi.explicitNullProfileUpdateBody(), token);

        assertUpdateRejected(empty, "request");
        assertUpdateRejected(explicitNulls, "request");
    }

    void assertUpdateRejected(Map<String, Object> body, String field, String token) {
        var response = UserApi.put(UserApi.USERS_PATH + "/me", body, token);

        assertUpdateRejected(response, field);
    }

    void assertUpdateRejected(Response response, String field) {
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("field")).isEqualTo(field);
        assertThat(response.jsonPath().getString("error")).isNotBlank();
    }
}
