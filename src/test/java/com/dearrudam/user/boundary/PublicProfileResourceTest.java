package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R8_1;
import static com.dearrudam.user.UserRequirement.Rn.R8_2;
import static com.dearrudam.user.UserRequirement.Rn.R8_3;
import static com.dearrudam.user.UserRequirement.Rn.R8_4;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.user.UserRequirement.Rn;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class PublicProfileResourceTest {

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void getPublicProfile(Rn requirement) {
        switch (requirement) {
            case R8_1 -> returnsPublicProfileWithoutEmail();
            case R8_2 -> omitsBioWhenAbsent();
            case R8_3 -> rejectsUnknownUserIds();
            case R8_4 -> servesProfilesWithoutAuthentication();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R8_1, R8_2, R8_3, R8_4);
    }

    void returnsPublicProfileWithoutEmail() {
        var id = UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", UserApi.VALID_PASSWORD, "Speaker bio");

        var response = UserApi.get(UserApi.USERS_PATH + "/" + id);

        assertThat(response.statusCode()).isEqualTo(200);
        var json = response.jsonPath();
        assertThat(json.getLong("id")).isEqualTo(id);
        assertThat(json.getString("name")).isEqualTo("Alice");
        assertThat(json.getList("roles", String.class)).containsExactly("SPEAKER");
        assertThat(json.getString("bio")).isEqualTo("Speaker bio");
        assertThat(response.body().asString()).doesNotContain("email", "password", "passwordHash", "createdAt");
    }

    void omitsBioWhenAbsent() {
        var id = UserApi.registerCoordinatorSucceeding("Carol", "carol@example.com", UserApi.VALID_PASSWORD, null);

        var response = UserApi.get(UserApi.USERS_PATH + "/" + id);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body().asString()).doesNotContain("\"bio\"");
        assertThat(response.jsonPath().getMap("$").keySet()).containsExactlyInAnyOrder("id", "name", "roles");
    }

    void rejectsUnknownUserIds() {
        var response = UserApi.get(UserApi.USERS_PATH + "/999");

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("error")).isEqualTo("user not found");
    }

    void servesProfilesWithoutAuthentication() {
        var id = UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", UserApi.VALID_PASSWORD, null);

        var response = UserApi.get(UserApi.USERS_PATH + "/" + id);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getLong("id")).isEqualTo(id);
    }
}
