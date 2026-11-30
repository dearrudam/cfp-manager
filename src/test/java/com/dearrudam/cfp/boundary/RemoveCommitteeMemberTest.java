package com.dearrudam.cfp.boundary;

import static com.dearrudam.cfp.CfpRequirement.Rn.R7_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R7_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R7_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R7_4;
import static com.dearrudam.cfp.CfpRequirement.Rn.R7_5;
import static com.dearrudam.cfp.CfpRequirement.Rn.R7_6;
import static com.dearrudam.cfp.boundary.CfpApi.committeeMemberPath;
import static com.dearrudam.cfp.boundary.CfpApi.delete;
import static com.dearrudam.cfp.boundary.CfpApi.jsonTree;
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
class RemoveCommitteeMemberTest {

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
    void removeCommitteeMember(Rn requirement) {
        switch (requirement) {
            case R7_1 -> removesMemberWhenAnotherRemains();
            case R7_2 -> respondsNotFoundForNonMember();
            case R7_3 -> rejectsRemovingLastMember();
            case R7_4 -> respondsNotFoundForMissingEventOrCfp();
            case R7_5 -> rejectsNonOwner();
            case R7_6 -> rejectsUnauthenticatedCaller();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R7_1), arguments(R7_2), arguments(R7_3), arguments(R7_4), arguments(R7_5),
                arguments(R7_6));
    }

    void removesMemberWhenAnotherRemains() {
        var owner = fixture.createUser("Remove Owner", "remove-owner@example.com", Role.COORDINATOR);
        var removed = fixture.createUser("Removed Member", "removed-member@example.com", Role.SPEAKER);
        var remaining = fixture.createUser("Remaining Member", "remaining-member@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);
        fixture.addMember(cfp, removed);
        fixture.addMember(cfp, remaining);

        var response = delete(committeeMemberPath(event.id, removed.id), tokenFor(owner.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(204);
        assertThat(response.asString()).isEmpty();
        assertThat(fixture.findMember(cfp.id, removed.id)).isEmpty();
        assertThat(fixture.findMember(cfp.id, remaining.id)).isPresent();
        assertThat(fixture.countMembers(cfp.id)).isEqualTo(1);
    }

    void respondsNotFoundForNonMember() {
        var owner = fixture.createUser("Non Member Owner", "non-member-owner@example.com", Role.COORDINATOR);
        var first = fixture.createUser("First Existing Member", "first-existing-member@example.com", Role.SPEAKER);
        var second = fixture.createUser("Second Existing Member", "second-existing-member@example.com", Role.SPEAKER);
        var nonMember = fixture.createUser("Non Member", "non-member@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);
        fixture.addMember(cfp, first);
        fixture.addMember(cfp, second);

        var response = delete(committeeMemberPath(event.id, nonMember.id), tokenFor(owner.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("committee member not found");
        assertThat(fixture.countMembers(cfp.id)).isEqualTo(2);
    }

    void rejectsRemovingLastMember() {
        var owner = fixture.createUser("Last Member Owner", "last-member-owner@example.com", Role.COORDINATOR);
        var last = fixture.createUser("Last Member", "last-member@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);
        fixture.addMember(cfp, last);

        var response = delete(committeeMemberPath(event.id, last.id), tokenFor(owner.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("cannot remove last committee member");
        assertThat(fixture.findMember(cfp.id, last.id)).isPresent();
    }

    void respondsNotFoundForMissingEventOrCfp() {
        var owner = fixture.createUser("Missing Remove Owner", "missing-remove-owner@example.com", Role.COORDINATOR);
        var member = fixture.createUser("Missing Remove Member", "missing-remove-member@example.com", Role.SPEAKER);
        var token = tokenFor(owner.email, Role.COORDINATOR);

        var missingEvent = delete(committeeMemberPath(UUID.randomUUID(), member.id), token);

        assertThat(missingEvent.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingEvent).get("error").asText()).isEqualTo("event not found");

        var event = fixture.createEvent(owner);

        var missingCfp = delete(committeeMemberPath(event.id, member.id), token);

        assertThat(missingCfp.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingCfp).get("error").asText()).isEqualTo("cfp not found");
    }

    void rejectsNonOwner() {
        var owner = fixture.createUser("Remove Real Owner", "remove-real-owner@example.com", Role.COORDINATOR);
        var caller = fixture.createUser("Remove Other Coordinator", "remove-other-coordinator@example.com", Role.COORDINATOR);
        var member = fixture.createUser("Remove Candidate", "remove-candidate@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);
        fixture.addMember(cfp, member);

        var response = delete(committeeMemberPath(event.id, member.id), tokenFor(caller.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("forbidden");
        assertThat(fixture.findMember(cfp.id, member.id)).isPresent();
    }

    void rejectsUnauthenticatedCaller() {
        var owner = fixture.createUser("Unauthenticated Remove Owner", "unauthenticated-remove-owner@example.com", Role.COORDINATOR);
        var member = fixture.createUser("Unauthenticated Remove Member", "unauthenticated-remove-member@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);
        fixture.addMember(cfp, member);
        var path = committeeMemberPath(event.id, member.id);

        var anonymous = delete(path);
        var invalidToken = delete(path, "not-a-token");

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(invalidToken.statusCode()).isEqualTo(401);
        for (var response : List.of(anonymous, invalidToken)) {
            assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        }
        assertThat(fixture.findMember(cfp.id, member.id)).isPresent();
    }
}
