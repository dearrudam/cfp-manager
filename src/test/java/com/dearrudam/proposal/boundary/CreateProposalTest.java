package com.dearrudam.proposal.boundary;

import static com.dearrudam.proposal.ProposalRequirement.Rn.R1_1;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R1_2;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R1_3;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R1_4;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R1_5;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R1_6;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R1_7;
import static com.dearrudam.proposal.boundary.ProposalApi.PROPOSALS;
import static com.dearrudam.proposal.boundary.ProposalApi.json;
import static com.dearrudam.proposal.boundary.ProposalApi.jsonTree;
import static com.dearrudam.proposal.boundary.ProposalApi.postJson;
import static com.dearrudam.proposal.boundary.ProposalApi.tokenFor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.cfp.entity.CfpStatus;
import com.dearrudam.proposal.ProposalRequirement.Rn;
import com.dearrudam.proposal.entity.ProposalStatus;
import com.dearrudam.user.entity.Role;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class CreateProposalTest {

    @Inject
    ProposalTestFixture fixture;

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
    void createProposal(Rn requirement) {
        switch (requirement) {
            case R1_1 -> createsSubmittedProposal();
            case R1_2 -> copiesProposalAsDraftWhenRequested();
            case R1_3 -> rejectsUnavailableOrClosedSubmissionTarget();
            case R1_4 -> rejectsInvalidInputByField();
            case R1_5 -> rejectsCallersWhoAreNotAuthenticatedSpeakers();
            case R1_6 -> doesNotCopyDraftWhenSaveAsDraftIsOmittedOrFalse();
            case R1_7 -> rejectsSubmissionAfterDeadline();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R1_1), arguments(R1_2), arguments(R1_3), arguments(R1_4), arguments(R1_5),
                arguments(R1_6), arguments(R1_7));
    }

    void createsSubmittedProposal() {
        var coordinator = fixture.createUser("Coordinator", "create-coordinator@example.com", Role.COORDINATOR);
        var speaker = fixture.createUser("Speaker", "create-speaker@example.com", Role.SPEAKER);
        var event = fixture.openEventWithCfp(coordinator);
        var payload = validPayload(event.id);
        payload.put("title", "a".repeat(255));
        payload.put("durationMinutes", 1);

        var response = postJson(PROPOSALS, json(payload), tokenFor(speaker.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(201);
        var body = jsonTree(response);
        assertThat(body.get("title").asText()).isEqualTo("a".repeat(255));
        assertThat(body.get("abstract").asText()).isEqualTo("Valid abstract");
        assertThat(body.get("level").asText()).isEqualTo("INTERMEDIATE");
        assertThat(body.get("durationMinutes").asInt()).isEqualTo(1);
        assertThat(body.get("status").asText()).isEqualTo("SUBMITTED");
        assertThat(body.get("eventId").asText()).isEqualTo(event.id.toString());
        assertThat(body.get("cfpId").asText()).isNotBlank();
        assertThat(body.get("owner").get("id").asText()).isEqualTo(speaker.id.toString());
        assertThat(body.get("owner").get("name").asText()).isEqualTo("Speaker");
        assertThat(body.get("speakers")).isEmpty();
        assertThat(body.has("draftId")).isFalse();
        var proposal = fixture.findProposal(UUID.fromString(body.get("id").asText())).orElseThrow();
        assertThat(proposal.status).isEqualTo(ProposalStatus.SUBMITTED);
    }

    void copiesProposalAsDraftWhenRequested() {
        var coordinator = fixture.createUser("Draft Coordinator", "draft-coordinator@example.com", Role.COORDINATOR);
        var speaker = fixture.createUser("Draft Speaker", "draft-speaker@example.com", Role.SPEAKER);
        var event = fixture.openEventWithCfp(coordinator);
        var payload = validPayload(event.id);
        payload.put("saveAsDraft", true);

        var response = postJson(PROPOSALS, json(payload), tokenFor(speaker.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(201);
        var body = jsonTree(response);
        assertThat(body.get("draftId")).isNotNull();
        var draft = fixture.findDraft(UUID.fromString(body.get("draftId").asText())).orElseThrow();
        assertThat(draft.title).isEqualTo("Valid Title");
        assertThat(draft.abstractText).isEqualTo("Valid abstract");
        assertThat(draft.level.name()).isEqualTo("INTERMEDIATE");
        assertThat(draft.durationMinutes).isEqualTo(45);
        assertThat(draft.owner.id).isEqualTo(speaker.id);
    }

    void rejectsUnavailableOrClosedSubmissionTarget() {
        var coordinator = fixture.createUser("Target Coordinator", "target-coordinator@example.com", Role.COORDINATOR);
        var speaker = fixture.createUser("Target Speaker", "target-speaker@example.com", Role.SPEAKER);
        var token = tokenFor(speaker.email, Role.SPEAKER);

        var missingEvent = postJson(PROPOSALS, json(validPayload(UUID.randomUUID())), token);
        assertThat(missingEvent.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingEvent).get("error").asText()).isEqualTo("event not found");

        var eventWithoutCfp = fixture.createEvent(coordinator);
        var missingCfp = postJson(PROPOSALS, json(validPayload(eventWithoutCfp.id)), token);
        assertThat(missingCfp.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingCfp).get("error").asText()).isEqualTo("cfp not found");

        var closedEvent = fixture.createEvent(coordinator);
        fixture.createCfp(closedEvent, CfpStatus.CLOSED);
        var closedCfp = postJson(PROPOSALS, json(validPayload(closedEvent.id)), token);
        assertThat(closedCfp.statusCode()).isEqualTo(409);
        assertThat(jsonTree(closedCfp).get("error").asText()).isEqualTo("cfp not open");
        assertThat(fixture.countProposals()).isZero();
    }

    void rejectsInvalidInputByField() {
        record InvalidCase(String field, Object value, boolean omit) {
        }
        var coordinator = fixture.createUser("Validation Coordinator", "validation-coordinator@example.com", Role.COORDINATOR);
        var speaker = fixture.createUser("Validation Speaker", "validation-speaker@example.com", Role.SPEAKER);
        var event = fixture.openEventWithCfp(coordinator);
        var token = tokenFor(speaker.email, Role.SPEAKER);
        var cases = List.of(
                new InvalidCase("eventId", null, true),
                new InvalidCase("eventId", "not-a-uuid", false),
                new InvalidCase("eventId", 42, false),
                new InvalidCase("title", null, true),
                new InvalidCase("title", " ", false),
                new InvalidCase("title", "a".repeat(256), false),
                new InvalidCase("title", 42, false),
                new InvalidCase("abstract", null, true),
                new InvalidCase("abstract", " ", false),
                new InvalidCase("abstract", Map.of("wrong", "type"), false),
                new InvalidCase("level", null, true),
                new InvalidCase("level", "EXPERT", false),
                new InvalidCase("level", 3, false),
                new InvalidCase("durationMinutes", null, true),
                new InvalidCase("durationMinutes", "45", false),
                new InvalidCase("durationMinutes", 1.5, false),
                new InvalidCase("durationMinutes", 0, false));

        for (var invalidCase : cases) {
            var payload = validPayload(event.id);
            if (invalidCase.omit()) {
                payload.remove(invalidCase.field());
            } else {
                payload.put(invalidCase.field(), invalidCase.value());
            }

            var response = postJson(PROPOSALS, json(payload), token);

            assertThat(response.statusCode()).as(invalidCase.field() + " " + invalidCase.value()).isEqualTo(400);
            var body = jsonTree(response);
            assertThat(body.get("error").asText()).isNotBlank();
            assertThat(body.get("field").asText()).isEqualTo(invalidCase.field());
        }
        assertThat(fixture.countProposals()).isZero();
    }

    void rejectsCallersWhoAreNotAuthenticatedSpeakers() {
        var coordinator = fixture.createUser("Access Coordinator", "access-coordinator@example.com", Role.COORDINATOR);
        var speaker = fixture.createUser("Access Speaker", "access-speaker@example.com", Role.SPEAKER);
        var event = fixture.openEventWithCfp(coordinator);
        var payload = json(validPayload(event.id));

        var anonymous = postJson(PROPOSALS, payload);
        var invalidToken = postJson(PROPOSALS, payload, "not-a-token");
        var coordinatorOnly = postJson(PROPOSALS, payload, tokenFor(coordinator.email, Role.COORDINATOR));

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(invalidToken.statusCode()).isEqualTo(401);
        assertThat(coordinatorOnly.statusCode()).isEqualTo(403);
        for (var response : List.of(anonymous, invalidToken, coordinatorOnly)) {
            assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        }
        assertThat(fixture.countProposals()).isZero();
    }

    void doesNotCopyDraftWhenSaveAsDraftIsOmittedOrFalse() {
        var coordinator = fixture.createUser("No Copy Coordinator", "no-copy-coordinator@example.com", Role.COORDINATOR);
        var speaker = fixture.createUser("No Copy Speaker", "no-copy-speaker@example.com", Role.SPEAKER);
        var event = fixture.openEventWithCfp(coordinator);
        var token = tokenFor(speaker.email, Role.SPEAKER);

        var omitted = postJson(PROPOSALS, json(validPayload(event.id)), token);
        var explicitFalsePayload = validPayload(event.id);
        explicitFalsePayload.put("saveAsDraft", false);
        var explicitFalse = postJson(PROPOSALS, json(explicitFalsePayload), token);

        assertThat(omitted.statusCode()).isEqualTo(201);
        assertThat(explicitFalse.statusCode()).isEqualTo(201);
        assertThat(jsonTree(omitted).has("draftId")).isFalse();
        assertThat(jsonTree(explicitFalse).has("draftId")).isFalse();
        assertThat(fixture.countDrafts()).isZero();
    }

    void rejectsSubmissionAfterDeadline() {
        var coordinator = fixture.createUser("Deadline Coordinator", "deadline-coordinator@example.com", Role.COORDINATOR);
        var speaker = fixture.createUser("Deadline Speaker", "deadline-speaker@example.com", Role.SPEAKER);
        var event = fixture.createEvent(coordinator);
        fixture.createCfp(event, CfpStatus.OPEN, Instant.now().minus(Duration.ofMinutes(1)));

        var response = postJson(PROPOSALS, json(validPayload(event.id)), tokenFor(speaker.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("submission deadline passed");
        assertThat(fixture.countProposals()).isZero();
    }

    Map<String, Object> validPayload(UUID eventId) {
        var payload = new LinkedHashMap<String, Object>();
        payload.put("eventId", eventId.toString());
        payload.put("title", "Valid Title");
        payload.put("abstract", "Valid abstract");
        payload.put("level", "INTERMEDIATE");
        payload.put("durationMinutes", 45);
        return payload;
    }
}
