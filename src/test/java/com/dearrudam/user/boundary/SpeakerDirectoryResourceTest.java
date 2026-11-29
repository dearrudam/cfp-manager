package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R3_1;
import static com.dearrudam.user.UserRequirement.Rn.R3_2;
import static com.dearrudam.user.UserRequirement.Rn.R3_3;
import static com.dearrudam.user.UserRequirement.Rn.R3_4;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.user.UserRequirement.Rn;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class SpeakerDirectoryResourceTest {

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void listSpeakers(Rn requirement) {
        switch (requirement) {
            case R3_1 -> returnsEverySpeaker();
            case R3_2 -> excludesOnlyTheAuthenticatedCaller();
            case R3_3 -> exposesOnlyPublicIdentityFields();
            case R3_4 -> ordersByDisplayName();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R3_1, R3_2, R3_3, R3_4);
    }

    void returnsEverySpeaker() {
        UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", UserApi.VALID_PASSWORD, null);
        UserApi.registerSpeakerSucceeding("Bob", "bob@example.com", UserApi.VALID_PASSWORD, null);
        UserApi.registerCoordinatorSucceeding("Carol", "carol@example.com", UserApi.VALID_PASSWORD, null);

        var response = UserApi.get(UserApi.SPEAKERS_PATH);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("name", String.class)).containsExactlyInAnyOrder("Alice", "Bob");
    }

    void excludesOnlyTheAuthenticatedCaller() {
        UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", UserApi.VALID_PASSWORD, null);
        UserApi.registerSpeakerSucceeding("Bob", "bob@example.com", UserApi.VALID_PASSWORD, null);
        var token = UserApi.loginSucceeding("alice@example.com", UserApi.VALID_PASSWORD);

        var authenticated = UserApi.get(UserApi.SPEAKERS_PATH, token);
        var anonymous = UserApi.get(UserApi.SPEAKERS_PATH);

        assertThat(authenticated.statusCode()).isEqualTo(200);
        assertThat(authenticated.jsonPath().getList("name", String.class)).containsExactly("Bob");
        assertThat(anonymous.jsonPath().getList("name", String.class)).containsExactlyInAnyOrder("Alice", "Bob");
    }

    void exposesOnlyPublicIdentityFields() {
        UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", UserApi.VALID_PASSWORD, "Speaker bio");

        var response = UserApi.get(UserApi.SPEAKERS_PATH);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getMap("[0]").keySet()).containsExactlyInAnyOrder("id", "name");
        assertThat(response.body().asString()).doesNotContain("email", "roles", "bio", "password", "passwordHash", "createdAt");
    }

    void ordersByDisplayName() {
        UserApi.registerSpeakerSucceeding("Charlie", "charlie@example.com", UserApi.VALID_PASSWORD, null);
        UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", UserApi.VALID_PASSWORD, null);
        UserApi.registerSpeakerSucceeding("Bob", "bob@example.com", UserApi.VALID_PASSWORD, null);

        var response = UserApi.get(UserApi.SPEAKERS_PATH);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("name", String.class)).containsExactly("Alice", "Bob", "Charlie");
    }
}
