package com.dearrudam.proposal.boundary;

import static com.dearrudam.proposal.ProposalRequirement.Rn.R4_1;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R4_2;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R4_3;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R4_4;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R4_5;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R4_6;
import static com.dearrudam.proposal.boundary.ProposalApi.json;
import static com.dearrudam.proposal.boundary.ProposalApi.jsonTree;
import static com.dearrudam.proposal.boundary.ProposalApi.proposalPath;
import static com.dearrudam.proposal.boundary.ProposalApi.putJson;
import static com.dearrudam.proposal.boundary.ProposalApi.tokenFor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.cfp.entity.CfpStatus;
import com.dearrudam.proposal.ProposalRequirement.Rn;
import com.dearrudam.proposal.entity.Proposal;
import com.dearrudam.proposal.entity.ProposalStatus;
import com.dearrudam.proposal.entity.TalkLevel;
import com.dearrudam.user.entity.Role;
import com.dearrudam.user.entity.User;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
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
class UpdateProposalTest {

    static final Instant CREATED_AT = Instant.parse("2026-03-10T10:00:00Z");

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
    void updateProposal(Rn requirement) {
        switch (requirement) {
            case R4_1 -> replacesMutableFieldsAndKeepsStatus();
            case R4_2 -> rejectsNonOwner();
            case R4_3 -> rejectsClosedCfp();
            case R4_4 -> respondsNotFoundForMissingProposal();
            case R4_5 -> rejectsCallersWhoAreNotAuthenticatedSpeakers();
            case R4_6 -> rejectsInvalidInputByField();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R4_1), arguments(R4_2), arguments(R4_3), arguments(R4_4), arguments(R4_5),
                arguments(R4_6));
    }

    void replacesMutableFieldsAndKeepsStatus() {
        var seed = seed(CfpStatus.OPEN);
        var payload = validPayload();
        payload.put("title", "a".repeat(255));
        payload.put("abstract", "Replacement abstract");
        payload.put("level", "ADVANCED");
        payload.put("durationMinutes", 1);

        var response = putJson(proposalPath(seed.proposal().id), json(payload), tokenFor(seed.owner().email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("title").asText()).isEqualTo("a".repeat(255));
        assertThat(body.get("abstract").asText()).isEqualTo("Replacement abstract");
        assertThat(body.get("level").asText()).isEqualTo("ADVANCED");
        assertThat(body.get("durationMinutes").asInt()).isEqualTo(1);
        assertThat(body.get("status").asText()).isEqualTo("SUBMITTED");
        var persisted = fixture.findProposal(seed.proposal().id).orElseThrow();
        assertThat(persisted.title).isEqualTo("a".repeat(255));
        assertThat(persisted.abstractText).isEqualTo("Replacement abstract");
        assertThat(persisted.level).isEqualTo(TalkLevel.ADVANCED);
        assertThat(persisted.durationMinutes).isEqualTo(1);
        assertThat(persisted.status).isEqualTo(ProposalStatus.SUBMITTED);
    }

    void rejectsNonOwner() {
        var seed = seed(CfpStatus.OPEN);
        var other = fixture.createUser("Update Other", "update-other@example.com", Role.SPEAKER);

        var response = putJson(proposalPath(seed.proposal().id), json(validPayload()), tokenFor(other.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("forbidden");
        assertThat(fixture.findProposal(seed.proposal().id).orElseThrow().title).isEqualTo("Original");
    }

    void rejectsClosedCfp() {
        var seed = seed(CfpStatus.CLOSED);

        var response = putJson(proposalPath(seed.proposal().id), json(validPayload()), tokenFor(seed.owner().email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("cfp not open");
        assertThat(fixture.findProposal(seed.proposal().id).orElseThrow().title).isEqualTo("Original");
    }

    void respondsNotFoundForMissingProposal() {
        var seed = seed(CfpStatus.OPEN);

        var response = putJson(proposalPath(UUID.randomUUID()), json(validPayload()), tokenFor(seed.owner().email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("proposal not found");
    }

    void rejectsCallersWhoAreNotAuthenticatedSpeakers() {
        var seed = seed(CfpStatus.OPEN);
        var coordinator = fixture.createUser("Update Coordinator", "update-coordinator@example.com", Role.COORDINATOR);
        var body = json(validPayload());

        var anonymous = putJson(proposalPath(seed.proposal().id), body);
        var invalidToken = putJson(proposalPath(seed.proposal().id), body, "not-a-token");
        var coordinatorOnly = putJson(proposalPath(seed.proposal().id), body, tokenFor(coordinator.email, Role.COORDINATOR));

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(invalidToken.statusCode()).isEqualTo(401);
        assertThat(coordinatorOnly.statusCode()).isEqualTo(403);
        for (var response : List.of(anonymous, invalidToken, coordinatorOnly)) {
            assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        }
        assertThat(fixture.findProposal(seed.proposal().id).orElseThrow().title).isEqualTo("Original");
    }

    void rejectsInvalidInputByField() {
        record InvalidCase(String field, Object value, boolean omit) {
        }
        var seed = seed(CfpStatus.OPEN);
        var token = tokenFor(seed.owner().email, Role.SPEAKER);
        var cases = List.of(
                new InvalidCase("title", null, true),
                new InvalidCase("title", " ", false),
                new InvalidCase("title", "a".repeat(256), false),
                new InvalidCase("title", 42, false),
                new InvalidCase("abstract", null, true),
                new InvalidCase("abstract", " ", false),
                new InvalidCase("abstract", List.of("wrong"), false),
                new InvalidCase("level", null, true),
                new InvalidCase("level", "EXPERT", false),
                new InvalidCase("level", 3, false),
                new InvalidCase("durationMinutes", null, true),
                new InvalidCase("durationMinutes", "45", false),
                new InvalidCase("durationMinutes", 1.5, false),
                new InvalidCase("durationMinutes", 0, false));

        for (var invalidCase : cases) {
            var payload = validPayload();
            if (invalidCase.omit()) {
                payload.remove(invalidCase.field());
            } else {
                payload.put(invalidCase.field(), invalidCase.value());
            }

            var response = putJson(proposalPath(seed.proposal().id), json(payload), token);

            assertThat(response.statusCode()).as(invalidCase.field() + " " + invalidCase.value()).isEqualTo(400);
            var body = jsonTree(response);
            assertThat(body.get("error").asText()).isNotBlank();
            assertThat(body.get("field").asText()).isEqualTo(invalidCase.field());
        }
        var persisted = fixture.findProposal(seed.proposal().id).orElseThrow();
        assertThat(persisted.title).isEqualTo("Original");
    }

    Seed seed(CfpStatus status) {
        var coordinator = fixture.createUser("Update Owner Coordinator", "update-owner-coordinator@example.com", Role.COORDINATOR);
        var owner = fixture.createUser("Update Owner", "update-owner@example.com", Role.SPEAKER);
        var event = fixture.createEvent(coordinator);
        var cfp = fixture.createCfp(event, status);
        var proposal = fixture.createProposal(owner, cfp, "Original", ProposalStatus.SUBMITTED, CREATED_AT);
        return new Seed(owner, proposal);
    }

    Map<String, Object> validPayload() {
        var payload = new LinkedHashMap<String, Object>();
        payload.put("title", "Replacement");
        payload.put("abstract", "Replacement abstract");
        payload.put("level", "BEGINNER");
        payload.put("durationMinutes", 30);
        return payload;
    }

    record Seed(User owner, Proposal proposal) {
    }
}
