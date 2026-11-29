package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R2_1;
import static com.dearrudam.user.UserRequirement.Rn.R2_2;
import static com.dearrudam.user.UserRequirement.Rn.R2_3;
import static com.dearrudam.user.UserRequirement.Rn.R2_4;
import static com.dearrudam.user.UserRequirement.Rn.R2_5;
import static com.dearrudam.user.UserRequirement.Rn.R2_6;
import static com.dearrudam.user.UserRequirement.Rn.R2_7;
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
class CoordinatorRegistrationResourceTest {

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void registerCoordinator(Rn requirement) {
        switch (requirement) {
            case R2_1 -> createsCoordinator();
            case R2_2 -> addsCoordinatorRoleToExistingAccount();
            case R2_3 -> rejectsMismatchedPassword();
            case R2_4 -> rejectsInvalidInput();
            case R2_5 -> normalizesEmailBeforeStoringAndLookup();
            case R2_6 -> rejectsInvalidPasswords();
            case R2_7 -> rejectsInvalidBios();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R2_1, R2_2, R2_3, R2_4, R2_5, R2_6, R2_7);
    }

    void createsCoordinator() {
        var response = UserApi.registerCoordinator(
                UserApi.registrationBody("Carol", "carol@example.com", UserApi.VALID_PASSWORD, null));

        assertThat(response.statusCode()).isEqualTo(201);
        var json = response.jsonPath();
        assertThat(json.getLong("id")).isPositive();
        assertThat(json.getString("name")).isEqualTo("Carol");
        assertThat(json.getString("email")).isEqualTo("carol@example.com");
        assertThat(json.getList("roles", String.class)).containsExactly("COORDINATOR");
        assertThat(json.getMap("$").keySet()).containsExactlyInAnyOrder("id", "name", "email", "roles");
        assertThat(response.body().asString()).doesNotContain("password", "passwordHash");
    }

    void addsCoordinatorRoleToExistingAccount() {
        UserApi.registerSpeakerSucceeding("Original", "shared@example.com", UserApi.VALID_PASSWORD, "Original bio");

        var withoutBio = UserApi.registerCoordinator(
                UserApi.registrationBody("Updated", "shared@example.com", UserApi.VALID_PASSWORD, null));
        var withBio = UserApi.registerCoordinator(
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
        UserApi.registerCoordinatorSucceeding("Original", "carol@example.com", UserApi.VALID_PASSWORD, null);

        var response = UserApi.registerCoordinator(
                UserApi.registrationBody("Updated", "carol@example.com", UserApi.OTHER_VALID_PASSWORD, null));

        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.jsonPath().getString("error")).isEqualTo("invalid credentials");
        assertThat(response.body().asString()).doesNotContain("\"field\"");
        assertThat(UserApi.login(UserApi.loginBody("carol@example.com", UserApi.VALID_PASSWORD)).statusCode()).isEqualTo(200);
        assertThat(UserApi.get(UserApi.COORDINATORS_PATH).jsonPath().getList("name", String.class)).containsExactly("Original");

        var maxLengthPassword = "Abc123!@" + "x".repeat(120);
        UserApi.registerCoordinatorSucceeding("Max", "max-collision@example.com", maxLengthPassword, null);
        var sameBcryptPrefix = UserApi.registerCoordinator(
                UserApi.registrationBody("Max", "max-collision@example.com", maxLengthPassword.substring(0, 127) + "y", null));

        assertThat(sameBcryptPrefix.statusCode()).isEqualTo(401);
    }

    void rejectsInvalidInput() {
        var invalidRegistrations = List.of(
                invalidRegistration(null, "carol@example.com", UserApi.VALID_PASSWORD, null, "name"),
                invalidRegistration(" ", "blank-name@example.com", UserApi.VALID_PASSWORD, null, "name"),
                invalidRegistration("a".repeat(256), "long-name@example.com", UserApi.VALID_PASSWORD, null, "name"),
                invalidRegistration("Carol", null, UserApi.VALID_PASSWORD, null, "email"),
                invalidRegistration("Carol", " ", UserApi.VALID_PASSWORD, null, "email"),
                invalidRegistration("Carol", "not-an-email", UserApi.VALID_PASSWORD, null, "email"),
                invalidRegistration("Carol", "a".repeat(250) + "@example.com", UserApi.VALID_PASSWORD, null, "email"));

        invalidRegistrations.forEach(invalid -> assertRegistrationRejected(invalid.body(), invalid.field()));
    }

    void normalizesEmailBeforeStoringAndLookup() {
        var created = UserApi.registerCoordinator(
                UserApi.registrationBody("Carol", "  CAROL@EXAMPLE.COM  ", UserApi.VALID_PASSWORD, null));

        assertThat(created.statusCode()).isEqualTo(201);
        assertThat(created.jsonPath().getString("email")).isEqualTo("carol@example.com");

        var existing = UserApi.registerCoordinator(
                UserApi.registrationBody("Carol Again", "carol@example.com", UserApi.VALID_PASSWORD, null));

        assertThat(existing.statusCode()).isEqualTo(200);
        assertThat(existing.jsonPath().getString("email")).isEqualTo("carol@example.com");
    }

    void rejectsInvalidPasswords() {
        var invalidPasswords = List.of(
                invalidRegistration("Carol", "missing-password@example.com", null, null, "password"),
                invalidRegistration("Carol", "blank-password@example.com", " ", null, "password"),
                invalidRegistration("Carol", "long-password@example.com", "Abc123!@" + "x".repeat(122), null, "password"),
                invalidRegistration("Carol", "few-digits@example.com", "Abcdef!@", null, "password"),
                invalidRegistration("Carol", "few-letters@example.com", "Ab12345!@", null, "password"),
                invalidRegistration("Carol", "no-uppercase@example.com", "abc123!@", null, "password"),
                invalidRegistration("Carol", "few-specials@example.com", "Abc123!", null, "password"));

        invalidPasswords.forEach(invalid -> assertRegistrationRejected(invalid.body(), invalid.field()));

        var maxLengthPassword = "Abc123!@" + "x".repeat(120);
        var maxLengthAccepted = UserApi.registerCoordinator(
                UserApi.registrationBody("Carol", "max-password@example.com", maxLengthPassword, null));

        assertThat(maxLengthAccepted.statusCode()).isEqualTo(201);

        var accepted = UserApi.registerCoordinator(
                UserApi.registrationBody("Carol", "allowed-characters@example.com", "Abc123!@é()-", null));

        assertThat(accepted.statusCode()).isEqualTo(201);
    }

    void rejectsInvalidBios() {
        var invalidBios = List.of(
                invalidRegistration("Carol", "blank-bio@example.com", UserApi.VALID_PASSWORD, " ", "bio"),
                invalidRegistration("Carol", "long-bio@example.com", UserApi.VALID_PASSWORD, "a".repeat(1001), "bio"));

        invalidBios.forEach(invalid -> assertRegistrationRejected(invalid.body(), invalid.field()));
    }

    InvalidRegistration invalidRegistration(
            String name, String email, String password, String bio, String field) {
        return new InvalidRegistration(UserApi.registrationBody(name, email, password, bio), field);
    }

    void assertRegistrationRejected(Map<String, Object> body, String field) {
        var response = UserApi.registerCoordinator(body);

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("field")).isEqualTo(field);
        assertThat(response.jsonPath().getString("error")).isNotBlank();
    }

    record InvalidRegistration(Map<String, Object> body, String field) {
    }
}
