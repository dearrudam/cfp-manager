package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R8_1;
import static com.dearrudam.user.UserRequirement.Rn.R8_2;
import static com.dearrudam.user.UserRequirement.Rn.R8_3;
import static com.dearrudam.user.UserRequirement.Rn.R8_4;
import static com.dearrudam.user.boundary.UserApi.getJson;
import static com.dearrudam.user.boundary.UserApi.jsonTree;
import static com.dearrudam.user.boundary.UserApi.textList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.user.UserRequirement.Rn;
import com.dearrudam.user.entity.Role;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class PublicProfileTest {

    static final String USERS = "/api/v1/users/";

    @Inject
    UserTestFixture fixture;

    @BeforeEach
    void reset() {
        fixture.reset();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void getPublicProfile(Rn requirement) {
        switch (requirement) {
            case R8_1 -> returnsPublicProfileWithoutEmail();
            case R8_2 -> omitsMissingBio();
            case R8_3 -> respondsNotFoundForUnknownUser();
            case R8_4 -> servesPublicProfileWithoutAuthentication();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R8_1), arguments(R8_2), arguments(R8_3), arguments(R8_4));
    }

    void returnsPublicProfileWithoutEmail() {
        var user = fixture.create("Public User", "public@example.com", "Public bio", Role.SPEAKER, Role.COORDINATOR);

        var response = getJson(USERS + user.id, Map.of(), null);

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("id").asText()).isEqualTo(user.id.toString());
        assertThat(body.get("name").asText()).isEqualTo("Public User");
        assertThat(textList(body, "roles")).containsExactlyInAnyOrder("SPEAKER", "COORDINATOR");
        assertThat(body.get("bio").asText()).isEqualTo("Public bio");
        assertThat(body.has("email")).isFalse();
    }

    void omitsMissingBio() {
        var user = fixture.create("No Bio", "no-bio@example.com", Role.SPEAKER);

        var response = getJson(USERS + user.id, Map.of(), null);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(jsonTree(response).has("bio")).isFalse();
    }

    void respondsNotFoundForUnknownUser() {
        var response = getJson(USERS + UUID.randomUUID(), Map.of(), null);

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(jsonTree(response).get("error").asText()).isNotBlank();
    }

    void servesPublicProfileWithoutAuthentication() {
        var user = fixture.create("Anonymous Visible", "anonymous-visible@example.com", Role.COORDINATOR);

        var response = getJson(USERS + user.id, Map.of(), null);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(jsonTree(response).get("id").asText()).isEqualTo(user.id.toString());
    }
}
