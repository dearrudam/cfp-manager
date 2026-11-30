package com.dearrudam.cfp.boundary;

import static com.dearrudam.cfp.CfpRequirement.Rn.R6_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R6_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R6_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R6_4;
import static com.dearrudam.cfp.CfpRequirement.Rn.R6_5;
import static com.dearrudam.cfp.CfpRequirement.Rn.R6_6;
import static com.dearrudam.cfp.boundary.CfpApi.committeeMemberJson;
import static com.dearrudam.cfp.boundary.CfpApi.committeePath;
import static com.dearrudam.cfp.boundary.CfpApi.jsonTree;
import static com.dearrudam.cfp.boundary.CfpApi.postJson;
import static com.dearrudam.cfp.boundary.CfpApi.tokenFor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.cfp.CfpRequirement.Rn;
import com.dearrudam.user.entity.Role;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class AddCommitteeMemberTest {

    @Inject
    CfpTestFixture fixture;

    @BeforeEach
    void reset() {
        fixture.reset();
    }

    @AfterEach
    void cleanUp() {
        fixture.reset();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void addCommitteeMember(Rn requirement) {
        switch (requirement) {
            case R6_1 -> addsExistingUser();
            case R6_2 -> rejectsDuplicateMember();
            case R6_3 -> respondsNotFoundForUnknownUser();
            case R6_4 -> respondsNotFoundForMissingEventOrCfp();
            case R6_5 -> rejectsNonOwner();
            case R6_6 -> rejectsUnauthenticatedCaller();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R6_1), arguments(R6_2), arguments(R6_3), arguments(R6_4), arguments(R6_5),
                arguments(R6_6));
    }

    void addsExistingUser() {
        var owner = fixture.createUser("Add Owner", "add-owner@example.com", Role.COORDINATOR);
        var member = fixture.createUser("Added Member", "added-member@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);
        var token = tokenFor(owner.email, Role.COORDINATOR);

        for (var invalidPayload : List.of("{}", committeeMemberJson(null), committeeMemberJson("not-a-uuid"))) {
            var invalid = postJson(committeePath(event.id), invalidPayload, token);

            assertThat(invalid.statusCode()).isEqualTo(400);
            var invalidBody = jsonTree(invalid);
            assertThat(invalidBody.get("error").asText()).isNotBlank();
            assertThat(invalidBody.get("field").asText()).isEqualTo("userId");
        }

        var response = postJson(committeePath(event.id), committeeMemberJson(member.id.toString()), token);

        assertThat(response.statusCode()).isEqualTo(201);
        var body = jsonTree(response);
        assertThat(body.size()).isEqualTo(3);
        assertThat(body.get("id").asText()).isNotBlank();
        assertThat(body.get("userId").asText()).isEqualTo(member.id.toString());
        assertThat(body.get("name").asText()).isEqualTo("Added Member");
        assertThat(fixture.findMember(cfp.id, member.id)).isPresent();
        assertThat(fixture.countMembers(cfp.id)).isEqualTo(1);
    }

    void rejectsDuplicateMember() {
        var owner = fixture.createUser("Duplicate Owner", "duplicate-owner@example.com", Role.COORDINATOR);
        var member = fixture.createUser("Duplicate Member", "duplicate-member@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);
        fixture.addMember(cfp, member);

        var response = postJson(committeePath(event.id), committeeMemberJson(member.id.toString()),
                tokenFor(owner.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("committee member already exists");
        assertThat(fixture.countMembers(cfp.id)).isEqualTo(1);
    }

    void respondsNotFoundForUnknownUser() {
        var owner = fixture.createUser("Unknown User Owner", "unknown-user-owner@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);

        var response = postJson(committeePath(event.id), committeeMemberJson(UUID.randomUUID().toString()),
                tokenFor(owner.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("user not found");
        assertThat(fixture.countMembers(cfp.id)).isZero();
    }

    void respondsNotFoundForMissingEventOrCfp() {
        var owner = fixture.createUser("Missing Add Owner", "missing-add-owner@example.com", Role.COORDINATOR);
        var member = fixture.createUser("Missing Add Member", "missing-add-member@example.com", Role.SPEAKER);
        var token = tokenFor(owner.email, Role.COORDINATOR);
        var payload = committeeMemberJson(member.id.toString());

        var missingEvent = postJson(committeePath(UUID.randomUUID()), payload, token);

        assertThat(missingEvent.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingEvent).get("error").asText()).isEqualTo("event not found");

        var event = fixture.createEvent(owner);

        var missingCfp = postJson(committeePath(event.id), payload, token);

        assertThat(missingCfp.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingCfp).get("error").asText()).isEqualTo("cfp not found");
    }

    void rejectsNonOwner() {
        var owner = fixture.createUser("Add Real Owner", "add-real-owner@example.com", Role.COORDINATOR);
        var caller = fixture.createUser("Add Other Coordinator", "add-other-coordinator@example.com", Role.COORDINATOR);
        var member = fixture.createUser("Add Candidate", "add-candidate@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);

        var response = postJson(committeePath(event.id), committeeMemberJson(member.id.toString()),
                tokenFor(caller.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("forbidden");
        assertThat(fixture.countMembers(cfp.id)).isZero();
    }

    void rejectsUnauthenticatedCaller() {
        var owner = fixture.createUser("Unauthenticated Add Owner", "unauthenticated-add-owner@example.com", Role.COORDINATOR);
        var member = fixture.createUser("Unauthenticated Add Member", "unauthenticated-add-member@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);
        var payload = committeeMemberJson(member.id.toString());

        var anonymous = postJson(committeePath(event.id), payload);
        var invalidToken = postJson(committeePath(event.id), payload, "not-a-token");

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(invalidToken.statusCode()).isEqualTo(401);
        for (var response : List.of(anonymous, invalidToken)) {
            assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        }
        assertThat(fixture.countMembers(cfp.id)).isZero();
    }
}
