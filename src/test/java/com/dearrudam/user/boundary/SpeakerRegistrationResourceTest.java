package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R1_1;
import static com.dearrudam.user.UserRequirement.Rn.R1_2;
import static com.dearrudam.user.UserRequirement.Rn.R1_3;
import static com.dearrudam.user.UserRequirement.Rn.R1_4;
import static com.dearrudam.user.UserRequirement.Rn.R1_5;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.user.UserRequirement.Rn;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class SpeakerRegistrationResourceTest {

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void registerSpeaker(Rn requirement) {
        switch (requirement) {
            case R1_1 -> createsSpeaker();
            case R1_2 -> addsSpeakerRoleToExistingAccount();
            case R1_3 -> rejectsMismatchedPassword();
            case R1_4 -> rejectsInvalidInput();
            case R1_5 -> normalizesEmailBeforeStoringAndLookup();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R1_1, R1_2, R1_3, R1_4, R1_5);
    }

    void createsSpeaker() {
        var response = UserApi.registerSpeaker(
                UserApi.registrationBody("Alice", "alice@example.com", "secret", "Speaker bio"));

        assertThat(response.statusCode()).isEqualTo(201);
        var json = response.jsonPath();
        assertThat(json.getLong("id")).isPositive();
        assertThat(json.getString("name")).isEqualTo("Alice");
        assertThat(json.getString("email")).isEqualTo("alice@example.com");
        assertThat(json.getList("roles", String.class)).containsExactly("SPEAKER");
        assertThat(json.getString("bio")).isEqualTo("Speaker bio");
        assertThat(json.getString("createdAt")).isNotBlank();
        assertThat(response.body().asString()).doesNotContain("password", "passwordHash");
    }

    void addsSpeakerRoleToExistingAccount() {
        UserApi.registerCoordinatorSucceeding("Original", "shared@example.com", "correct-secret", "Original bio");

        var withoutBio = UserApi.registerSpeaker(
                UserApi.registrationBody("Updated", "shared@example.com", "correct-secret", null));
        var withBio = UserApi.registerSpeaker(
                UserApi.registrationBody("Updated", "shared@example.com", "correct-secret", "Updated bio"));

        assertThat(withoutBio.statusCode()).isEqualTo(200);
        assertThat(withoutBio.jsonPath().getString("bio")).isEqualTo("Original bio");
        assertThat(withBio.statusCode()).isEqualTo(200);
        var json = withBio.jsonPath();
        assertThat(json.getString("name")).isEqualTo("Updated");
        assertThat(json.getString("bio")).isEqualTo("Updated bio");
        assertThat(json.getList("roles", String.class)).containsExactlyInAnyOrder("COORDINATOR", "SPEAKER");
        assertThat(UserApi.login(UserApi.loginBody("shared@example.com", "correct-secret")).statusCode()).isEqualTo(200);
    }

    void rejectsMismatchedPassword() {
        UserApi.registerSpeakerSucceeding("Original", "alice@example.com", "correct-secret", "Original bio");

        var response = UserApi.registerSpeaker(
                UserApi.registrationBody("Updated", "alice@example.com", "wrong-secret", "Updated bio"));

        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.jsonPath().getString("error")).isEqualTo("invalid credentials");
        assertThat(response.body().asString()).doesNotContain("\"field\"");
        assertThat(UserApi.login(UserApi.loginBody("alice@example.com", "correct-secret")).statusCode()).isEqualTo(200);
        assertThat(UserApi.get("/api/speakers").jsonPath().getList("name", String.class)).containsExactly("Original");
    }

    void rejectsInvalidInput() {
        var response = UserApi.registerSpeaker(
                UserApi.registrationBody("Alice", "not-an-email", "secret", null));

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("field")).isEqualTo("email");
        assertThat(response.jsonPath().getString("error")).isNotBlank();
    }

    void normalizesEmailBeforeStoringAndLookup() {
        var created = UserApi.registerSpeaker(
                UserApi.registrationBody("Alice", "  ALICE@EXAMPLE.COM  ", "secret", null));

        assertThat(created.statusCode()).isEqualTo(201);
        assertThat(created.jsonPath().getString("email")).isEqualTo("alice@example.com");

        var existing = UserApi.registerSpeaker(
                UserApi.registrationBody("Alice Again", "alice@example.com", "secret", null));

        assertThat(existing.statusCode()).isEqualTo(200);
        assertThat(existing.jsonPath().getString("email")).isEqualTo("alice@example.com");
    }
}
