package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R2_1;
import static com.dearrudam.user.UserRequirement.Rn.R2_2;
import static com.dearrudam.user.UserRequirement.Rn.R2_3;
import static com.dearrudam.user.UserRequirement.Rn.R2_4;
import static com.dearrudam.user.UserRequirement.Rn.R2_5;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.user.UserRequirement.Rn;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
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
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R2_1, R2_2, R2_3, R2_4, R2_5);
    }

    void createsCoordinator() {
        var response = UserApi.registerCoordinator(
                UserApi.registrationBody("Carol", "carol@example.com", "secret", null));

        assertThat(response.statusCode()).isEqualTo(201);
        var json = response.jsonPath();
        assertThat(json.getLong("id")).isPositive();
        assertThat(json.getString("name")).isEqualTo("Carol");
        assertThat(json.getString("email")).isEqualTo("carol@example.com");
        assertThat(json.getList("roles", String.class)).containsExactly("COORDINATOR");
        assertThat(json.getString("createdAt")).isNotBlank();
        assertThat(response.body().asString()).doesNotContain("password", "passwordHash");
    }

    void addsCoordinatorRoleToExistingAccount() {
        UserApi.registerSpeakerSucceeding("Original", "shared@example.com", "correct-secret", "Original bio");

        var withoutBio = UserApi.registerCoordinator(
                UserApi.registrationBody("Updated", "shared@example.com", "correct-secret", null));
        var withBio = UserApi.registerCoordinator(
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
        UserApi.registerCoordinatorSucceeding("Original", "carol@example.com", "correct-secret", null);

        var response = UserApi.registerCoordinator(
                UserApi.registrationBody("Updated", "carol@example.com", "wrong-secret", null));

        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.jsonPath().getString("error")).isEqualTo("invalid credentials");
        assertThat(response.body().asString()).doesNotContain("\"field\"");
        assertThat(UserApi.login(UserApi.loginBody("carol@example.com", "correct-secret")).statusCode()).isEqualTo(200);
        assertThat(UserApi.get("/api/coordinators").jsonPath().getList("name", String.class)).containsExactly("Original");
    }

    void rejectsInvalidInput() {
        var response = UserApi.registerCoordinator(
                UserApi.registrationBody("Carol", "not-an-email", "secret", null));

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("field")).isEqualTo("email");
        assertThat(response.jsonPath().getString("error")).isNotBlank();
    }

    void normalizesEmailBeforeStoringAndLookup() {
        var created = UserApi.registerCoordinator(
                UserApi.registrationBody("Carol", "  CAROL@EXAMPLE.COM  ", "secret", null));

        assertThat(created.statusCode()).isEqualTo(201);
        assertThat(created.jsonPath().getString("email")).isEqualTo("carol@example.com");

        var existing = UserApi.registerCoordinator(
                UserApi.registrationBody("Carol Again", "carol@example.com", "secret", null));

        assertThat(existing.statusCode()).isEqualTo(200);
        assertThat(existing.jsonPath().getString("email")).isEqualTo("carol@example.com");
    }
}
