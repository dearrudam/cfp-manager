package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R1_1;
import static com.dearrudam.user.UserRequirement.Rn.R1_2;
import static com.dearrudam.user.UserRequirement.Rn.R1_3;
import static com.dearrudam.user.UserRequirement.Rn.R1_4;
import static com.dearrudam.user.UserRequirement.Rn.R1_5;
import static com.dearrudam.user.UserRequirement.Rn.R1_6;
import static com.dearrudam.user.UserRequirement.Rn.R1_7;
import static com.dearrudam.user.UserRequirement.Rn.R2_1;
import static com.dearrudam.user.UserRequirement.Rn.R2_2;
import static com.dearrudam.user.UserRequirement.Rn.R2_3;
import static com.dearrudam.user.UserRequirement.Rn.R2_4;
import static com.dearrudam.user.UserRequirement.Rn.R2_5;
import static com.dearrudam.user.UserRequirement.Rn.R2_6;
import static com.dearrudam.user.UserRequirement.Rn.R2_7;
import static com.dearrudam.user.boundary.UserApi.jsonTree;
import static com.dearrudam.user.boundary.UserApi.postJson;
import static com.dearrudam.user.boundary.UserApi.registrationJson;
import static com.dearrudam.user.boundary.UserApi.textList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.user.UserRequirement.Rn;
import com.dearrudam.user.entity.Role;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class RegistrationTest {

    static final String SPEAKERS = "/api/v1/speakers";
    static final String COORDINATORS = "/api/v1/coordinators";

    @Inject
    UserTestFixture fixture;

    @BeforeEach
    void reset() {
        fixture.reset();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("speakerRequirements")
    void registerSpeaker(Rn requirement) {
        switch (requirement) {
            case R1_1 -> createsSpeakerAccount();
            case R1_2 -> addsSpeakerRoleToExistingAccount();
            case R1_3 -> rejectsSpeakerRegistrationWithWrongPassword();
            case R1_4 -> rejectsInvalidSpeakerRegistrationInput();
            case R1_5 -> normalizesSpeakerEmail();
            case R1_6 -> rejectsInvalidSpeakerPasswords();
            case R1_7 -> rejectsInvalidSpeakerBio();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("coordinatorRequirements")
    void registerCoordinator(Rn requirement) {
        switch (requirement) {
            case R2_1 -> createsCoordinatorAccount();
            case R2_2 -> addsCoordinatorRoleToExistingAccount();
            case R2_3 -> rejectsCoordinatorRegistrationWithWrongPassword();
            case R2_4 -> rejectsInvalidCoordinatorRegistrationInput();
            case R2_5 -> normalizesCoordinatorEmail();
            case R2_6 -> rejectsInvalidCoordinatorPasswords();
            case R2_7 -> rejectsInvalidCoordinatorBio();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> speakerRequirements() {
        return Stream.of(arguments(R1_1), arguments(R1_2), arguments(R1_3), arguments(R1_4), arguments(R1_5),
                arguments(R1_6), arguments(R1_7));
    }

    static Stream<Arguments> coordinatorRequirements() {
        return Stream.of(arguments(R2_1), arguments(R2_2), arguments(R2_3), arguments(R2_4), arguments(R2_5),
                arguments(R2_6), arguments(R2_7));
    }

    void createsSpeakerAccount() {
        createsAccount(SPEAKERS, Role.SPEAKER);
    }

    void createsCoordinatorAccount() {
        createsAccount(COORDINATORS, Role.COORDINATOR);
    }

    void createsAccount(String endpoint, Role role) {
        var response = postJson(endpoint,
                registrationJson("Ada Lovelace", "ada@example.com", UserTestFixture.PASSWORD, "First programmer"));

        assertThat(response.statusCode()).isEqualTo(201);
        var body = jsonTree(response);
        assertThat(body.get("id").asText()).isNotBlank();
        assertThat(body.get("name").asText()).isEqualTo("Ada Lovelace");
        assertThat(body.get("email").asText()).isEqualTo("ada@example.com");
        assertThat(textList(body, "roles")).containsExactly(role.name());
        assertThat(body.get("bio").asText()).isEqualTo("First programmer");
        assertThat(fixture.count()).isEqualTo(1);
    }

    void addsSpeakerRoleToExistingAccount() {
        addsRoleToExistingAccount(SPEAKERS, Role.COORDINATOR, Role.SPEAKER);
    }

    void addsCoordinatorRoleToExistingAccount() {
        addsRoleToExistingAccount(COORDINATORS, Role.SPEAKER, Role.COORDINATOR);
    }

    void addsRoleToExistingAccount(String endpoint, Role existingRole, Role addedRole) {
        var existing = fixture.create("Original Name", "shared@example.com", "Original bio", existingRole);

        var response = postJson(endpoint,
                registrationJson("Updated Name", "shared@example.com", UserTestFixture.PASSWORD, "Updated bio"));

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("id").asText()).isEqualTo(existing.id.toString());
        assertThat(body.get("name").asText()).isEqualTo("Updated Name");
        assertThat(body.get("email").asText()).isEqualTo("shared@example.com");
        assertThat(textList(body, "roles")).containsExactlyInAnyOrder(existingRole.name(), addedRole.name());
        assertThat(body.get("bio").asText()).isEqualTo("Updated bio");
        assertThat(fixture.count()).isEqualTo(1);

        var nullBioResponse = postJson(endpoint,
                registrationJson("Updated Again", "shared@example.com", UserTestFixture.PASSWORD, null));

        assertThat(nullBioResponse.statusCode()).isEqualTo(200);
        var nullBioBody = jsonTree(nullBioResponse);
        assertThat(nullBioBody.get("name").asText()).isEqualTo("Updated Again");
        assertThat(nullBioBody.get("bio").asText()).isEqualTo("Updated bio");
    }

    void rejectsSpeakerRegistrationWithWrongPassword() {
        rejectsRegistrationWithWrongPassword(SPEAKERS, Role.COORDINATOR);
    }

    void rejectsCoordinatorRegistrationWithWrongPassword() {
        rejectsRegistrationWithWrongPassword(COORDINATORS, Role.SPEAKER);
    }

    void rejectsRegistrationWithWrongPassword(String endpoint, Role existingRole) {
        fixture.create("Existing User", "existing@example.com", existingRole);

        var response = postJson(endpoint,
                registrationJson("Existing User", "existing@example.com", "Xyz987!@", null));

        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        var user = fixture.findByEmail("existing@example.com").orElseThrow();
        assertThat(user.roles).containsExactly(existingRole);
    }

    void rejectsInvalidSpeakerRegistrationInput() {
        rejectsInvalidRegistrationInput(SPEAKERS);
    }

    void rejectsInvalidCoordinatorRegistrationInput() {
        rejectsInvalidRegistrationInput(COORDINATORS);
    }

    void rejectsInvalidRegistrationInput(String endpoint) {
        record InvalidInput(String name, String email, String expectedField) {
        }
        var longName = "a".repeat(256);
        var longEmail = "a".repeat(244) + "@example.com";
        var cases = List.of(
                new InvalidInput(null, "valid@example.com", "name"),
                new InvalidInput(" ", "valid@example.com", "name"),
                new InvalidInput(longName, "valid@example.com", "name"),
                new InvalidInput("Valid Name", null, "email"),
                new InvalidInput("Valid Name", " ", "email"),
                new InvalidInput("Valid Name", "not-an-email", "email"),
                new InvalidInput("Valid Name", longEmail, "email"));

        for (var invalid : cases) {
            var response = postJson(endpoint, registrationJson(invalid.name(), invalid.email(), UserTestFixture.PASSWORD, null));

            assertThat(response.statusCode()).isEqualTo(400);
            var body = jsonTree(response);
            assertThat(body.get("error").asText()).isNotBlank();
            assertThat(body.get("field").asText()).isEqualTo(invalid.expectedField());
        }
        assertThat(fixture.count()).isZero();
    }

    void normalizesSpeakerEmail() {
        normalizesEmail(SPEAKERS);
    }

    void normalizesCoordinatorEmail() {
        normalizesEmail(COORDINATORS);
    }

    void normalizesEmail(String endpoint) {
        var response = postJson(endpoint,
                registrationJson("Mixed Case", "  Mixed@Example.COM  ", UserTestFixture.PASSWORD, null));

        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(jsonTree(response).get("email").asText()).isEqualTo("mixed@example.com");

        var existingResponse = postJson(endpoint,
                registrationJson("Mixed Case Again", "MIXED@EXAMPLE.COM", UserTestFixture.PASSWORD, null));

        assertThat(existingResponse.statusCode()).isEqualTo(200);
        assertThat(fixture.count()).isEqualTo(1);
    }

    void rejectsInvalidSpeakerPasswords() {
        rejectsInvalidPasswords(SPEAKERS);
    }

    void rejectsInvalidCoordinatorPasswords() {
        rejectsInvalidPasswords(COORDINATORS);
    }

    void rejectsInvalidPasswords(String endpoint) {
        var tooLong = "Abc123!@" + "a".repeat(121);
        var invalidPasswords = Arrays.asList(
                null,
                "",
                "   ",
                tooLong,
                "Abc12!@#",
                "Ab123!@#",
                "abc123!@",
                "Abc123!x");

        for (var invalidPassword : invalidPasswords) {
            var response = postJson(endpoint,
                    registrationJson("Password User", "password@example.com", invalidPassword, null));

            assertThat(response.statusCode()).isEqualTo(400);
            assertThat(jsonTree(response).get("field").asText()).isEqualTo("password");
        }
        assertThat(fixture.count()).isZero();

        var accepted = postJson(endpoint,
                registrationJson("Password User", "password@example.com", "Abc123!@()-", null));

        assertThat(accepted.statusCode()).isEqualTo(201);
    }

    void rejectsInvalidSpeakerBio() {
        rejectsInvalidBio(SPEAKERS);
    }

    void rejectsInvalidCoordinatorBio() {
        rejectsInvalidBio(COORDINATORS);
    }

    void rejectsInvalidBio(String endpoint) {
        var invalidBios = List.of(" ", "a".repeat(1001));

        for (var invalidBio : invalidBios) {
            var response = postJson(endpoint,
                    registrationJson("Bio User", "bio@example.com", UserTestFixture.PASSWORD, invalidBio));

            assertThat(response.statusCode()).isEqualTo(400);
            assertThat(jsonTree(response).get("field").asText()).isEqualTo("bio");
        }
        assertThat(fixture.count()).isZero();
    }
}
