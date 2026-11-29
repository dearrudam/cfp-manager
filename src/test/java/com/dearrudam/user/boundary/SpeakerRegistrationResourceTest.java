package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R1_1;
import static com.dearrudam.user.UserRequirement.Rn.R1_2;
import static com.dearrudam.user.UserRequirement.Rn.R1_3;
import static com.dearrudam.user.UserRequirement.Rn.R1_4;
import static com.dearrudam.user.UserRequirement.Rn.R1_5;
import static com.dearrudam.user.UserRequirement.Rn.R1_6;
import static com.dearrudam.user.UserRequirement.Rn.R1_7;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.user.UserRequirement.Rn;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Map;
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
            case R1_6 -> rejectsInvalidPasswords();
            case R1_7 -> rejectsInvalidBios();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R1_1, R1_2, R1_3, R1_4, R1_5, R1_6, R1_7);
    }

    void createsSpeaker() {
        var response = UserApi.registerSpeaker(
                UserApi.registrationBody("Alice", "alice@example.com", UserApi.VALID_PASSWORD, "Speaker bio"));

        assertThat(response.statusCode()).isEqualTo(201);
        var json = response.jsonPath();
        assertThat(json.getLong("id")).isPositive();
        assertThat(json.getString("name")).isEqualTo("Alice");
        assertThat(json.getString("email")).isEqualTo("alice@example.com");
        assertThat(json.getList("roles", String.class)).containsExactly("SPEAKER");
        assertThat(json.getString("bio")).isEqualTo("Speaker bio");
        assertThat(json.getMap("$").keySet()).containsExactlyInAnyOrder("id", "name", "email", "roles", "bio");
        assertThat(response.body().asString()).doesNotContain("password", "passwordHash");
    }

    void addsSpeakerRoleToExistingAccount() {
        UserApi.registerCoordinatorSucceeding("Original", "shared@example.com", UserApi.VALID_PASSWORD, "Original bio");

        var withoutBio = UserApi.registerSpeaker(
                UserApi.registrationBody("Updated", "shared@example.com", UserApi.VALID_PASSWORD, null));
        var withBio = UserApi.registerSpeaker(
                UserApi.registrationBody("Updated", "shared@example.com", UserApi.VALID_PASSWORD, "Updated bio"));

        assertThat(withoutBio.statusCode()).isEqualTo(200);
        assertThat(withoutBio.jsonPath().getString("bio")).isEqualTo("Original bio");
        assertThat(withBio.statusCode()).isEqualTo(200);
        var json = withBio.jsonPath();
        assertThat(json.getString("name")).isEqualTo("Updated");
        assertThat(json.getString("bio")).isEqualTo("Updated bio");
        assertThat(json.getList("roles", String.class)).containsExactlyInAnyOrder("COORDINATOR", "SPEAKER");
        assertThat(UserApi.login(UserApi.loginBody("shared@example.com", UserApi.VALID_PASSWORD)).statusCode()).isEqualTo(200);
    }

    void rejectsMismatchedPassword() {
        UserApi.registerSpeakerSucceeding("Original", "alice@example.com", UserApi.VALID_PASSWORD, "Original bio");

        var response = UserApi.registerSpeaker(
                UserApi.registrationBody("Updated", "alice@example.com", UserApi.OTHER_VALID_PASSWORD, "Updated bio"));

        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.jsonPath().getString("error")).isEqualTo("invalid credentials");
        assertThat(response.body().asString()).doesNotContain("\"field\"");
        assertThat(UserApi.login(UserApi.loginBody("alice@example.com", UserApi.VALID_PASSWORD)).statusCode()).isEqualTo(200);
        assertThat(UserApi.get(UserApi.SPEAKERS_PATH).jsonPath().getList("name", String.class)).containsExactly("Original");

        var maxLengthPassword = "Abc123!@" + "x".repeat(120);
        UserApi.registerSpeakerSucceeding("Max", "max-collision@example.com", maxLengthPassword, null);
        var sameBcryptPrefix = UserApi.registerSpeaker(
                UserApi.registrationBody("Max", "max-collision@example.com", maxLengthPassword.substring(0, 127) + "y", null));

        assertThat(sameBcryptPrefix.statusCode()).isEqualTo(401);
    }

    void rejectsInvalidInput() {
        var invalidRegistrations = List.of(
                invalidRegistration(null, "alice@example.com", UserApi.VALID_PASSWORD, null, "name"),
                invalidRegistration(" ", "blank-name@example.com", UserApi.VALID_PASSWORD, null, "name"),
                invalidRegistration("a".repeat(256), "long-name@example.com", UserApi.VALID_PASSWORD, null, "name"),
                invalidRegistration("Alice", null, UserApi.VALID_PASSWORD, null, "email"),
                invalidRegistration("Alice", " ", UserApi.VALID_PASSWORD, null, "email"),
                invalidRegistration("Alice", "not-an-email", UserApi.VALID_PASSWORD, null, "email"),
                invalidRegistration("Alice", "a".repeat(250) + "@example.com", UserApi.VALID_PASSWORD, null, "email"));

        invalidRegistrations.forEach(invalid -> assertRegistrationRejected(invalid.body(), invalid.field()));
    }

    void normalizesEmailBeforeStoringAndLookup() {
        var created = UserApi.registerSpeaker(
                UserApi.registrationBody("Alice", "  ALICE@EXAMPLE.COM  ", UserApi.VALID_PASSWORD, null));

        assertThat(created.statusCode()).isEqualTo(201);
        assertThat(created.jsonPath().getString("email")).isEqualTo("alice@example.com");

        var existing = UserApi.registerSpeaker(
                UserApi.registrationBody("Alice Again", "alice@example.com", UserApi.VALID_PASSWORD, null));

        assertThat(existing.statusCode()).isEqualTo(200);
        assertThat(existing.jsonPath().getString("email")).isEqualTo("alice@example.com");
    }

    void rejectsInvalidPasswords() {
        var invalidPasswords = List.of(
                invalidRegistration("Alice", "missing-password@example.com", null, null, "password"),
                invalidRegistration("Alice", "blank-password@example.com", " ", null, "password"),
                invalidRegistration("Alice", "long-password@example.com", "Abc123!@" + "x".repeat(122), null, "password"),
                invalidRegistration("Alice", "few-digits@example.com", "Abcdef!@", null, "password"),
                invalidRegistration("Alice", "few-letters@example.com", "Ab12345!@", null, "password"),
                invalidRegistration("Alice", "no-uppercase@example.com", "abc123!@", null, "password"),
                invalidRegistration("Alice", "few-specials@example.com", "Abc123!", null, "password"));

        invalidPasswords.forEach(invalid -> assertRegistrationRejected(invalid.body(), invalid.field()));

        var maxLengthPassword = "Abc123!@" + "x".repeat(120);
        var maxLengthAccepted = UserApi.registerSpeaker(
                UserApi.registrationBody("Alice", "max-password@example.com", maxLengthPassword, null));

        assertThat(maxLengthAccepted.statusCode()).isEqualTo(201);

        var accepted = UserApi.registerSpeaker(
                UserApi.registrationBody("Alice", "allowed-characters@example.com", "Abc123!@é()-", null));

        assertThat(accepted.statusCode()).isEqualTo(201);
    }

    void rejectsInvalidBios() {
        var invalidBios = List.of(
                invalidRegistration("Alice", "blank-bio@example.com", UserApi.VALID_PASSWORD, " ", "bio"),
                invalidRegistration("Alice", "long-bio@example.com", UserApi.VALID_PASSWORD, "a".repeat(1001), "bio"));

        invalidBios.forEach(invalid -> assertRegistrationRejected(invalid.body(), invalid.field()));
    }

    InvalidRegistration invalidRegistration(
            String name, String email, String password, String bio, String field) {
        return new InvalidRegistration(UserApi.registrationBody(name, email, password, bio), field);
    }

    void assertRegistrationRejected(Map<String, Object> body, String field) {
        var response = UserApi.registerSpeaker(body);

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("field")).isEqualTo(field);
        assertThat(response.jsonPath().getString("error")).isNotBlank();
    }

    record InvalidRegistration(Map<String, Object> body, String field) {
    }
}
