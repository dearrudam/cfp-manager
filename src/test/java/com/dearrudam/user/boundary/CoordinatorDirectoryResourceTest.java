package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R4_1;
import static com.dearrudam.user.UserRequirement.Rn.R4_2;
import static com.dearrudam.user.UserRequirement.Rn.R4_3;
import static com.dearrudam.user.UserRequirement.Rn.R4_4;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.user.UserRequirement.Rn;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class CoordinatorDirectoryResourceTest {

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void listCoordinators(Rn requirement) {
        switch (requirement) {
            case R4_1 -> returnsEveryCoordinator();
            case R4_2 -> excludesOnlyTheAuthenticatedCaller();
            case R4_3 -> exposesOnlyPublicIdentityFields();
            case R4_4 -> ordersByDisplayName();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R4_1, R4_2, R4_3, R4_4);
    }

    void returnsEveryCoordinator() {
        UserApi.registerCoordinatorSucceeding("Carol", "carol@example.com", UserApi.VALID_PASSWORD, null);
        UserApi.registerCoordinatorSucceeding("Daniel", "daniel@example.com", UserApi.VALID_PASSWORD, null);
        UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", UserApi.VALID_PASSWORD, null);

        var response = UserApi.get(UserApi.COORDINATORS_PATH);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("name", String.class)).containsExactlyInAnyOrder("Carol", "Daniel");
    }

    void excludesOnlyTheAuthenticatedCaller() {
        UserApi.registerCoordinatorSucceeding("Carol", "carol@example.com", UserApi.VALID_PASSWORD, null);
        UserApi.registerCoordinatorSucceeding("Daniel", "daniel@example.com", UserApi.VALID_PASSWORD, null);
        var token = UserApi.loginSucceeding("carol@example.com", UserApi.VALID_PASSWORD);

        var authenticated = UserApi.get(UserApi.COORDINATORS_PATH, token);
        var anonymous = UserApi.get(UserApi.COORDINATORS_PATH);

        assertThat(authenticated.statusCode()).isEqualTo(200);
        assertThat(authenticated.jsonPath().getList("name", String.class)).containsExactly("Daniel");
        assertThat(anonymous.jsonPath().getList("name", String.class)).containsExactlyInAnyOrder("Carol", "Daniel");
    }

    void exposesOnlyPublicIdentityFields() {
        UserApi.registerCoordinatorSucceeding("Carol", "carol@example.com", UserApi.VALID_PASSWORD, null);

        var response = UserApi.get(UserApi.COORDINATORS_PATH);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getMap("[0]").keySet()).containsExactlyInAnyOrder("id", "name");
        assertThat(response.body().asString()).doesNotContain("email", "roles", "bio", "password", "passwordHash", "createdAt");
    }

    void ordersByDisplayName() {
        UserApi.registerCoordinatorSucceeding("Charlie", "charlie@example.com", UserApi.VALID_PASSWORD, null);
        UserApi.registerCoordinatorSucceeding("Alice", "alice@example.com", UserApi.VALID_PASSWORD, null);
        UserApi.registerCoordinatorSucceeding("Bob", "bob@example.com", UserApi.VALID_PASSWORD, null);

        var response = UserApi.get(UserApi.COORDINATORS_PATH);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("name", String.class)).containsExactly("Alice", "Bob", "Charlie");
    }
}
