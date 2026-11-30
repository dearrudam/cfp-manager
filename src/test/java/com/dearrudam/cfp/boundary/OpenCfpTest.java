package com.dearrudam.cfp.boundary;

import static com.dearrudam.cfp.CfpRequirement.Rn.R3_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_4;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_5;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_6;
import static com.dearrudam.cfp.boundary.CfpApi.jsonTree;
import static com.dearrudam.cfp.boundary.CfpApi.openPath;
import static com.dearrudam.cfp.boundary.CfpApi.post;
import static com.dearrudam.cfp.boundary.CfpApi.tokenFor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.cfp.CfpRequirement.Rn;
import com.dearrudam.cfp.entity.CfpStatus;
import com.dearrudam.user.entity.Role;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class OpenCfpTest {

    static final Instant PREVIOUSLY_OPENED = Instant.parse("2027-01-10T10:00:00Z");
    static final Instant PREVIOUSLY_CLOSED = Instant.parse("2027-01-20T10:00:00Z");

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
    void openCfp(Rn requirement) {
        switch (requirement) {
            case R3_1 -> opensClosedCfpWithCommitteeMember();
            case R3_2 -> rejectsAlreadyOpenCfp();
            case R3_3 -> rejectsCfpWithoutCommitteeMembers();
            case R3_4 -> respondsNotFoundForMissingEventOrCfp();
            case R3_5 -> rejectsNonOwner();
            case R3_6 -> rejectsUnauthenticatedCaller();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R3_1), arguments(R3_2), arguments(R3_3), arguments(R3_4), arguments(R3_5),
                arguments(R3_6));
    }

    void opensClosedCfpWithCommitteeMember() {
        var owner = fixture.createUser("Open Owner", "open-owner@example.com", Role.COORDINATOR);
        var member = fixture.createUser("Open Member", "open-member@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event, CfpStatus.CLOSED, PREVIOUSLY_OPENED, PREVIOUSLY_CLOSED);
        fixture.addMember(cfp, member);
        var beforeOpening = Instant.now();

        var response = post(openPath(event.id), tokenFor(owner.email, Role.COORDINATOR));

        var afterOpening = Instant.now();
        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.size()).isEqualTo(4);
        assertThat(body.get("id").asText()).isEqualTo(cfp.id.toString());
        assertThat(body.get("eventId").asText()).isEqualTo(event.id.toString());
        assertThat(body.get("status").asText()).isEqualTo("OPEN");
        assertThat(body.has("closedAt")).isFalse();
        var openedAt = Instant.parse(body.get("openedAt").asText());
        assertThat(openedAt).isAfterOrEqualTo(beforeOpening);
        assertThat(openedAt).isBeforeOrEqualTo(afterOpening);
        var persisted = fixture.findCfp(cfp.id).orElseThrow();
        assertThat(persisted.status).isEqualTo(CfpStatus.OPEN);
        assertThat(persisted.openedAt).isNotNull();
        assertThat(persisted.closedAt).isNull();
    }

    void rejectsAlreadyOpenCfp() {
        var owner = fixture.createUser("Already Open Owner", "already-open-owner@example.com", Role.COORDINATOR);
        var member = fixture.createUser("Already Open Member", "already-open-member@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event, CfpStatus.OPEN, PREVIOUSLY_OPENED, null);
        fixture.addMember(cfp, member);

        var response = post(openPath(event.id), tokenFor(owner.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("cfp already open");
        var persisted = fixture.findCfp(cfp.id).orElseThrow();
        assertThat(persisted.status).isEqualTo(CfpStatus.OPEN);
        assertThat(persisted.openedAt).isEqualTo(PREVIOUSLY_OPENED);
    }

    void rejectsCfpWithoutCommitteeMembers() {
        var owner = fixture.createUser("No Committee Owner", "no-committee-owner@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);

        var response = post(openPath(event.id), tokenFor(owner.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("cfp has no committee members");
        assertThat(fixture.findCfp(cfp.id).orElseThrow().status).isEqualTo(CfpStatus.CLOSED);
    }

    void respondsNotFoundForMissingEventOrCfp() {
        var owner = fixture.createUser("Missing Open Owner", "missing-open-owner@example.com", Role.COORDINATOR);
        var token = tokenFor(owner.email, Role.COORDINATOR);

        var missingEvent = post(openPath(UUID.randomUUID()), token);

        assertThat(missingEvent.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingEvent).get("error").asText()).isEqualTo("event not found");

        var event = fixture.createEvent(owner);

        var missingCfp = post(openPath(event.id), token);

        assertThat(missingCfp.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingCfp).get("error").asText()).isEqualTo("cfp not found");
    }

    void rejectsNonOwner() {
        var owner = fixture.createUser("Open Real Owner", "open-real-owner@example.com", Role.COORDINATOR);
        var caller = fixture.createUser("Open Other Coordinator", "open-other-coordinator@example.com", Role.COORDINATOR);
        var member = fixture.createUser("Open Committee Member", "open-committee-member@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);
        fixture.addMember(cfp, member);

        var response = post(openPath(event.id), tokenFor(caller.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("forbidden");
        assertThat(fixture.findCfp(cfp.id).orElseThrow().status).isEqualTo(CfpStatus.CLOSED);
    }

    void rejectsUnauthenticatedCaller() {
        var owner = fixture.createUser("Unauthenticated Open Owner", "unauthenticated-open-owner@example.com", Role.COORDINATOR);
        var member = fixture.createUser("Unauthenticated Open Member", "unauthenticated-open-member@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);
        fixture.addMember(cfp, member);

        var anonymous = post(openPath(event.id));
        var invalidToken = post(openPath(event.id), "not-a-token");

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(invalidToken.statusCode()).isEqualTo(401);
        for (var response : List.of(anonymous, invalidToken)) {
            assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        }
        assertThat(fixture.findCfp(cfp.id).orElseThrow().status).isEqualTo(CfpStatus.CLOSED);
    }
}
