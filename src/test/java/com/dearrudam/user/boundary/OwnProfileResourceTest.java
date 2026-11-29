package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R6_1;
import static com.dearrudam.user.UserRequirement.Rn.R6_2;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.user.UserRequirement.Rn;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class OwnProfileResourceTest {

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void getOwnProfile(Rn requirement) {
        switch (requirement) {
            case R6_1 -> returnsAuthenticatedProfile();
            case R6_2 -> rejectsMissingAndInvalidTokens();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R6_1, R6_2);
    }

    void returnsAuthenticatedProfile() {
        var id = UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", UserApi.VALID_PASSWORD, "Speaker bio");
        var token = UserApi.loginSucceeding("alice@example.com", UserApi.VALID_PASSWORD);

        var response = UserApi.get(UserApi.USERS_PATH + "/me", token);

        assertThat(response.statusCode()).isEqualTo(200);
        var json = response.jsonPath();
        assertThat(json.getLong("id")).isEqualTo(id);
        assertThat(json.getString("name")).isEqualTo("Alice");
        assertThat(json.getString("email")).isEqualTo("alice@example.com");
        assertThat(json.getList("roles", String.class)).containsExactly("SPEAKER");
        assertThat(json.getString("bio")).isEqualTo("Speaker bio");
        assertThat(json.getMap("$").keySet()).containsExactlyInAnyOrder("id", "name", "email", "roles", "bio");
        assertThat(response.body().asString()).doesNotContain("password", "passwordHash");
    }

    void rejectsMissingAndInvalidTokens() {
        var missing = UserApi.get(UserApi.USERS_PATH + "/me");
        var invalid = UserApi.get(UserApi.USERS_PATH + "/me", "invalid-token");

        assertThat(missing.statusCode()).isEqualTo(401);
        assertThat(missing.jsonPath().getString("error")).isEqualTo("unauthorized");
        assertThat(invalid.statusCode()).isEqualTo(401);
        assertThat(invalid.jsonPath().getString("error")).isEqualTo("unauthorized");
    }
}
