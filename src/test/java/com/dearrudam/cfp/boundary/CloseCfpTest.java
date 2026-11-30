package com.dearrudam.cfp.boundary;

import static com.dearrudam.cfp.CfpRequirement.Rn.R4_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R4_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R4_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R4_4;
import static com.dearrudam.cfp.CfpRequirement.Rn.R4_5;
import static com.dearrudam.cfp.boundary.CfpApi.closePath;
import static com.dearrudam.cfp.boundary.CfpApi.jsonTree;
import static com.dearrudam.cfp.boundary.CfpApi.post;
import static com.dearrudam.cfp.boundary.CfpApi.tokenFor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.cfp.CfpRequirement.Rn;
import com.dearrudam.cfp.entity.CfpStatus;
import com.dearrudam.proposal.entity.ProposalStatus;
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
class CloseCfpTest {

    static final Instant OPENED_AT = Instant.parse("2027-01-10T10:00:00Z");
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
    void closeCfp(Rn requirement) {
        switch (requirement) {
            case R4_1 -> closesOpenCfp();
            case R4_2 -> rejectsAlreadyClosedCfp();
            case R4_3 -> respondsNotFoundForMissingEventOrCfp();
            case R4_4 -> rejectsNonOwner();
            case R4_5 -> rejectsUnauthenticatedCaller();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R4_1), arguments(R4_2), arguments(R4_3), arguments(R4_4), arguments(R4_5));
    }

    void closesOpenCfp() {
        var owner = fixture.createUser("Close Owner", "close-owner@example.com", Role.COORDINATOR);
        var speaker = fixture.createUser("Close Speaker", "close-speaker@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event, CfpStatus.OPEN, OPENED_AT, null);
        var firstSubmitted = fixture.createProposal(speaker, cfp, "First Submitted", ProposalStatus.SUBMITTED);
        var secondSubmitted = fixture.createProposal(speaker, cfp, "Second Submitted", ProposalStatus.SUBMITTED);
        var alreadyEval = fixture.createProposal(speaker, cfp, "Already Eval", ProposalStatus.EVAL);
        var approved = fixture.createProposal(speaker, cfp, "Approved", ProposalStatus.APPROVED);
        var rejected = fixture.createProposal(speaker, cfp, "Rejected", ProposalStatus.REJECTED);
        var otherEvent = fixture.createEvent(owner);
        var otherCfp = fixture.createCfp(otherEvent, CfpStatus.OPEN, OPENED_AT, null);
        var otherSubmitted = fixture.createProposal(speaker, otherCfp, "Other Submitted", ProposalStatus.SUBMITTED);
        var beforeClosing = Instant.now();

        var response = post(closePath(event.id), tokenFor(owner.email, Role.COORDINATOR));

        var afterClosing = Instant.now();
        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.size()).isEqualTo(7);
        assertThat(body.get("submissionDeadline").asText()).isEqualTo(CfpTestFixture.EVENT_START.toString());
        assertThat(body.get("acceptingSubmissions").asBoolean()).isFalse();
        assertThat(body.get("id").asText()).isEqualTo(cfp.id.toString());
        assertThat(body.get("eventId").asText()).isEqualTo(event.id.toString());
        assertThat(body.get("status").asText()).isEqualTo("CLOSED");
        assertThat(body.get("openedAt").asText()).isEqualTo(OPENED_AT.toString());
        var closedAt = Instant.parse(body.get("closedAt").asText());
        assertThat(closedAt).isAfterOrEqualTo(beforeClosing);
        assertThat(closedAt).isBeforeOrEqualTo(afterClosing);
        var persisted = fixture.findCfp(cfp.id).orElseThrow();
        assertThat(persisted.status).isEqualTo(CfpStatus.CLOSED);
        assertThat(persisted.openedAt).isEqualTo(OPENED_AT);
        assertThat(persisted.closedAt).isNotNull();
        assertThat(fixture.findProposal(firstSubmitted.id).orElseThrow().status).isEqualTo(ProposalStatus.EVAL);
        assertThat(fixture.findProposal(secondSubmitted.id).orElseThrow().status).isEqualTo(ProposalStatus.EVAL);
        assertThat(fixture.findProposal(alreadyEval.id).orElseThrow().status).isEqualTo(ProposalStatus.EVAL);
        assertThat(fixture.findProposal(approved.id).orElseThrow().status).isEqualTo(ProposalStatus.APPROVED);
        assertThat(fixture.findProposal(rejected.id).orElseThrow().status).isEqualTo(ProposalStatus.REJECTED);
        assertThat(fixture.findProposal(otherSubmitted.id).orElseThrow().status).isEqualTo(ProposalStatus.SUBMITTED);
    }

    void rejectsAlreadyClosedCfp() {
        var owner = fixture.createUser("Already Closed Owner", "already-closed-owner@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event, CfpStatus.CLOSED, OPENED_AT, PREVIOUSLY_CLOSED);

        var response = post(closePath(event.id), tokenFor(owner.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("cfp already closed");
        var persisted = fixture.findCfp(cfp.id).orElseThrow();
        assertThat(persisted.status).isEqualTo(CfpStatus.CLOSED);
        assertThat(persisted.closedAt).isEqualTo(PREVIOUSLY_CLOSED);
    }

    void respondsNotFoundForMissingEventOrCfp() {
        var owner = fixture.createUser("Missing Close Owner", "missing-close-owner@example.com", Role.COORDINATOR);
        var token = tokenFor(owner.email, Role.COORDINATOR);

        var missingEvent = post(closePath(UUID.randomUUID()), token);

        assertThat(missingEvent.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingEvent).get("error").asText()).isEqualTo("event not found");

        var event = fixture.createEvent(owner);

        var missingCfp = post(closePath(event.id), token);

        assertThat(missingCfp.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingCfp).get("error").asText()).isEqualTo("cfp not found");
    }

    void rejectsNonOwner() {
        var owner = fixture.createUser("Close Real Owner", "close-real-owner@example.com", Role.COORDINATOR);
        var caller = fixture.createUser("Close Other Coordinator", "close-other-coordinator@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event, CfpStatus.OPEN, OPENED_AT, null);

        var response = post(closePath(event.id), tokenFor(caller.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("forbidden");
        assertThat(fixture.findCfp(cfp.id).orElseThrow().status).isEqualTo(CfpStatus.OPEN);
    }

    void rejectsUnauthenticatedCaller() {
        var owner = fixture.createUser("Unauthenticated Close Owner", "unauthenticated-close-owner@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event, CfpStatus.OPEN, OPENED_AT, null);

        var anonymous = post(closePath(event.id));
        var invalidToken = post(closePath(event.id), "not-a-token");

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(invalidToken.statusCode()).isEqualTo(401);
        for (var response : List.of(anonymous, invalidToken)) {
            assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        }
        assertThat(fixture.findCfp(cfp.id).orElseThrow().status).isEqualTo(CfpStatus.OPEN);
    }
}
