package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R6_1;
import static com.dearrudam.user.UserRequirement.Rn.R6_2;
import static com.dearrudam.user.UserRequirement.Rn.R7_1;
import static com.dearrudam.user.UserRequirement.Rn.R7_2;
import static com.dearrudam.user.UserRequirement.Rn.R7_3;
import static com.dearrudam.user.UserRequirement.Rn.R7_4;
import static com.dearrudam.user.boundary.UserApi.getJson;
import static com.dearrudam.user.boundary.UserApi.jsonTree;
import static com.dearrudam.user.boundary.UserApi.profileUpdateJson;
import static com.dearrudam.user.boundary.UserApi.putJson;
import static com.dearrudam.user.boundary.UserApi.textList;
import static com.dearrudam.user.boundary.UserApi.tokenFor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.user.UserRequirement.Rn;
import com.dearrudam.user.entity.Role;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class OwnProfileTest {

    static final String ME = "/api/v1/users/me";

    @Inject
    UserTestFixture fixture;

    @BeforeEach
    void reset() {
        fixture.reset();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("getRequirements")
    void getOwnProfile(Rn requirement) {
        switch (requirement) {
            case R6_1 -> returnsOwnProfile();
            case R6_2 -> rejectsUnauthenticatedProfileRead();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("updateRequirements")
    void updateOwnProfile(Rn requirement) {
        switch (requirement) {
            case R7_1 -> appliesOnlyProvidedProfileFields();
            case R7_2 -> rejectsInvalidProfileFields();
            case R7_3 -> rejectsUnauthenticatedProfileUpdate();
            case R7_4 -> rejectsProfileUpdateWithoutMutableField();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> getRequirements() {
        return Stream.of(arguments(R6_1), arguments(R6_2));
    }

    static Stream<Arguments> updateRequirements() {
        return Stream.of(arguments(R7_1), arguments(R7_2), arguments(R7_3), arguments(R7_4));
    }

    void returnsOwnProfile() {
        var user = fixture.create("Profile User", "profile@example.com", "Profile bio", Role.SPEAKER, Role.COORDINATOR);
        var token = tokenFor(user.email, Role.SPEAKER, Role.COORDINATOR);

        var response = getJson(ME, token);

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("id").asText()).isEqualTo(user.id.toString());
        assertThat(body.get("name").asText()).isEqualTo("Profile User");
        assertThat(body.get("email").asText()).isEqualTo("profile@example.com");
        assertThat(textList(body, "roles")).containsExactlyInAnyOrder("SPEAKER", "COORDINATOR");
        assertThat(body.get("bio").asText()).isEqualTo("Profile bio");
    }

    void rejectsUnauthenticatedProfileRead() {
        var anonymous = getJson(ME, Map.of(), null);
        var invalidToken = getJson(ME, Map.of(), "not-a-token");

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(invalidToken.statusCode()).isEqualTo(401);
        assertThat(jsonTree(anonymous).get("error").asText()).isNotBlank();
        assertThat(jsonTree(invalidToken).get("error").asText()).isNotBlank();
    }

    void appliesOnlyProvidedProfileFields() {
        var user = fixture.create("Original Name", "update@example.com", "Original bio", Role.SPEAKER);
        var token = tokenFor(user.email, Role.SPEAKER);

        var nameResponse = putJson(ME, profileUpdateJson("Updated Name", null), token);

        assertThat(nameResponse.statusCode()).isEqualTo(200);
        var nameBody = jsonTree(nameResponse);
        assertThat(nameBody.get("name").asText()).isEqualTo("Updated Name");
        assertThat(nameBody.get("bio").asText()).isEqualTo("Original bio");
        assertThat(nameBody.get("email").asText()).isEqualTo("update@example.com");

        var bioResponse = putJson(ME, profileUpdateJson(null, "Updated bio"), token);

        assertThat(bioResponse.statusCode()).isEqualTo(200);
        var bioBody = jsonTree(bioResponse);
        assertThat(bioBody.get("name").asText()).isEqualTo("Updated Name");
        assertThat(bioBody.get("bio").asText()).isEqualTo("Updated bio");
    }

    void rejectsInvalidProfileFields() {
        var user = fixture.create("Valid Name", "valid@example.com", "Valid bio", Role.SPEAKER);
        var token = tokenFor(user.email, Role.SPEAKER);
        record InvalidUpdate(String name, String bio, String expectedField) {
        }
        var cases = List.of(
                new InvalidUpdate(" ", null, "name"),
                new InvalidUpdate("a".repeat(256), null, "name"),
                new InvalidUpdate(null, " ", "bio"),
                new InvalidUpdate(null, "a".repeat(1001), "bio"));

        for (var invalid : cases) {
            var response = putJson(ME, profileUpdateJson(invalid.name(), invalid.bio()), token);

            assertThat(response.statusCode()).isEqualTo(400);
            var body = jsonTree(response);
            assertThat(body.get("error").asText()).isNotBlank();
            assertThat(body.get("field").asText()).isEqualTo(invalid.expectedField());
        }
        var unchanged = fixture.findByEmail("valid@example.com").orElseThrow();
        assertThat(unchanged.name).isEqualTo("Valid Name");
        assertThat(unchanged.bio).isEqualTo("Valid bio");
    }

    void rejectsUnauthenticatedProfileUpdate() {
        var anonymous = putJson(ME, profileUpdateJson("Updated", null));
        var invalidToken = putJson(ME, profileUpdateJson("Updated", null), "not-a-token");

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(invalidToken.statusCode()).isEqualTo(401);
        assertThat(jsonTree(anonymous).get("error").asText()).isNotBlank();
        assertThat(jsonTree(invalidToken).get("error").asText()).isNotBlank();
    }

    void rejectsProfileUpdateWithoutMutableField() {
        var user = fixture.create("No Update", "no-update@example.com", Role.SPEAKER);
        var token = tokenFor(user.email, Role.SPEAKER);

        for (var payload : List.of("{}", profileUpdateJson(null, null))) {
            var response = putJson(ME, payload, token);

            assertThat(response.statusCode()).isEqualTo(400);
            var body = jsonTree(response);
            assertThat(body.get("error").asText()).isNotBlank();
            assertThat(body.get("field").asText()).isEqualTo("request");
        }
    }
}
