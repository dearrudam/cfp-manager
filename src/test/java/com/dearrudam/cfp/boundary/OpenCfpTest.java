package com.dearrudam.cfp.boundary;

import static com.dearrudam.cfp.CfpRequirement.Rn.R3_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_4;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_5;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_6;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_7;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_8;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_9;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_10;
import static com.dearrudam.cfp.boundary.CfpApi.deadlineJson;
import static com.dearrudam.cfp.boundary.CfpApi.jsonTree;
import static com.dearrudam.cfp.boundary.CfpApi.openPath;
import static com.dearrudam.cfp.boundary.CfpApi.post;
import static com.dearrudam.cfp.boundary.CfpApi.postJson;
import static com.dearrudam.cfp.boundary.CfpApi.tokenFor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.cfp.CfpRequirement.Rn;
import com.dearrudam.cfp.entity.Cfp;
import com.dearrudam.cfp.entity.CfpStatus;
import com.dearrudam.user.entity.Role;
import com.dearrudam.user.entity.User;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.Duration;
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
            case R3_7 -> replacesDeadlineWhenProvided();
            case R3_8 -> keepsDeadlineWhenOmitted();
            case R3_9 -> rejectsInvalidDeadline();
            case R3_10 -> rejectsOpeningWhenEffectiveDeadlinePassed();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R3_1), arguments(R3_2), arguments(R3_3), arguments(R3_4), arguments(R3_5),
                arguments(R3_6), arguments(R3_7), arguments(R3_8), arguments(R3_9), arguments(R3_10));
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
        assertThat(body.size()).isEqualTo(6);
        assertThat(body.get("submissionDeadline").asText()).isEqualTo(CfpTestFixture.EVENT_START.toString());
        assertThat(body.get("acceptingSubmissions").asBoolean()).isTrue();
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

    void replacesDeadlineWhenProvided() {
        var owner = fixture.createUser("Replace Deadline Owner", "replace-deadline-owner@example.com", Role.COORDINATOR);
        var cfp = closedCfpWithMember(owner, CfpTestFixture.EVENT_START);
        var deadline = Instant.parse("2027-03-15T18:00:00Z");

        var response = postJson(openPath(cfp.event.id), deadlineJson(deadline.toString()), tokenFor(owner.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("status").asText()).isEqualTo("OPEN");
        assertThat(body.get("submissionDeadline").asText()).isEqualTo(deadline.toString());
        assertThat(fixture.findCfp(cfp.id).orElseThrow().submissionDeadline).isEqualTo(deadline);
    }

    void keepsDeadlineWhenOmitted() {
        var owner = fixture.createUser("Keep Deadline Owner", "keep-deadline-owner@example.com", Role.COORDINATOR);
        var current = Instant.parse("2027-02-01T12:00:00Z");
        var token = tokenFor(owner.email, Role.COORDINATOR);

        for (var request : List.<String>of("", "{}", deadlineJson(null))) {
            var cfp = closedCfpWithMember(owner, current);

            var response = request.isEmpty()
                    ? post(openPath(cfp.event.id), token)
                    : postJson(openPath(cfp.event.id), request, token);

            assertThat(response.statusCode()).as("request %s", request).isEqualTo(200);
            assertThat(jsonTree(response).get("submissionDeadline").asText()).isEqualTo(current.toString());
            assertThat(fixture.findCfp(cfp.id).orElseThrow().submissionDeadline).isEqualTo(current);
        }
    }

    void rejectsInvalidDeadline() {
        var owner = fixture.createUser("Invalid Open Deadline Owner", "invalid-open-deadline-owner@example.com", Role.COORDINATOR);
        var cfp = closedCfpWithMember(owner, CfpTestFixture.EVENT_START);
        var token = tokenFor(owner.email, Role.COORDINATOR);
        var afterEventStart = CfpTestFixture.EVENT_START.plusSeconds(1).toString();

        for (var invalid : List.<Object>of("not-an-instant", "", 1234, List.of(), afterEventStart)) {
            var response = postJson(openPath(cfp.event.id), deadlineJson(invalid), token);

            assertThat(response.statusCode()).as("deadline %s", invalid).isEqualTo(400);
            assertThat(jsonTree(response).get("field").asText()).isEqualTo("submissionDeadline");
        }
        var persisted = fixture.findCfp(cfp.id).orElseThrow();
        assertThat(persisted.status).isEqualTo(CfpStatus.CLOSED);
        assertThat(persisted.submissionDeadline).isEqualTo(CfpTestFixture.EVENT_START);
    }

    void rejectsOpeningWhenEffectiveDeadlinePassed() {
        var owner = fixture.createUser("Passed Deadline Owner", "passed-deadline-owner@example.com", Role.COORDINATOR);
        var token = tokenFor(owner.email, Role.COORDINATOR);
        var past = Instant.now().minus(Duration.ofDays(1));
        var expired = closedCfpWithMember(owner, past);

        var currentPassed = post(openPath(expired.event.id), token);

        assertThat(currentPassed.statusCode()).isEqualTo(409);
        assertThat(jsonTree(currentPassed).get("error").asText()).isEqualTo("submission deadline passed");
        assertThat(fixture.findCfp(expired.id).orElseThrow().status).isEqualTo(CfpStatus.CLOSED);

        var current = closedCfpWithMember(owner, CfpTestFixture.EVENT_START);

        var providedPassed = postJson(openPath(current.event.id), deadlineJson(past.toString()), token);

        assertThat(providedPassed.statusCode()).isEqualTo(409);
        assertThat(jsonTree(providedPassed).get("error").asText()).isEqualTo("submission deadline passed");
        var unchanged = fixture.findCfp(current.id).orElseThrow();
        assertThat(unchanged.status).isEqualTo(CfpStatus.CLOSED);
        assertThat(unchanged.submissionDeadline).isEqualTo(CfpTestFixture.EVENT_START);

        var providedFuture = postJson(openPath(expired.event.id), deadlineJson(CfpTestFixture.EVENT_START.toString()), token);

        assertThat(providedFuture.statusCode()).isEqualTo(200);
        assertThat(jsonTree(providedFuture).get("status").asText()).isEqualTo("OPEN");
    }

    Cfp closedCfpWithMember(User owner, Instant submissionDeadline) {
        var member = fixture.createUser("Member " + UUID.randomUUID(), UUID.randomUUID() + "@example.com", Role.SPEAKER);
        var event = fixture.createEvent("Event " + UUID.randomUUID(), owner);
        var cfp = fixture.createCfp(event, CfpStatus.CLOSED, null, null, submissionDeadline);
        fixture.addMember(cfp, member);
        return cfp;
    }
}
