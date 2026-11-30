package com.dearrudam.proposal.boundary;

import static com.dearrudam.proposal.ProposalRequirement.Rn.R6_1;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R6_2;
import static com.dearrudam.proposal.boundary.ProposalApi.PROPOSALS;
import static com.dearrudam.proposal.boundary.ProposalApi.get;
import static com.dearrudam.proposal.boundary.ProposalApi.json;
import static com.dearrudam.proposal.boundary.ProposalApi.jsonTree;
import static com.dearrudam.proposal.boundary.ProposalApi.postJson;
import static com.dearrudam.proposal.boundary.ProposalApi.proposalPath;
import static com.dearrudam.proposal.boundary.ProposalApi.speakersPath;
import static com.dearrudam.proposal.boundary.ProposalApi.tokenFor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.cfp.entity.CfpStatus;
import com.dearrudam.proposal.ProposalRequirement.Rn;
import com.dearrudam.proposal.entity.ProposalStatus;
import com.dearrudam.user.entity.Role;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class ProposalRepresentationTest {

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
    void proposalRepresentation(Rn requirement) {
        switch (requirement) {
            case R6_1 -> representsCompleteProposalWithoutTimestamps();
            case R6_2 -> representsEveryStatusWithExactName();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R6_1), arguments(R6_2));
    }

    void representsCompleteProposalWithoutTimestamps() {
        var coordinator = fixture.createUser("Representation Coordinator", "representation-coordinator@example.com", Role.COORDINATOR);
        var owner = fixture.createUser("Representation Owner", "representation-owner@example.com", Role.SPEAKER);
        var coSpeaker = fixture.createUser("Representation Co Speaker", "representation-co-speaker@example.com", Role.SPEAKER);
        var event = fixture.openEventWithCfp(coordinator);
        var token = tokenFor(owner.email, Role.SPEAKER);
        var payload = new LinkedHashMap<String, Object>();
        payload.put("eventId", event.id.toString());
        payload.put("title", "Complete Representation");
        payload.put("abstract", "Complete abstract");
        payload.put("level", "ADVANCED");
        payload.put("durationMinutes", 50);
        payload.put("saveAsDraft", true);
        var created = postJson(PROPOSALS, json(payload), token);
        var proposalId = UUID.fromString(jsonTree(created).get("id").asText());
        postJson(speakersPath(proposalId), json(Map.of("userId", coSpeaker.id.toString())), token);

        var response = get(proposalPath(proposalId), tokenFor(coordinator.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.size()).isEqualTo(11);
        assertThat(body.get("id").asText()).isEqualTo(proposalId.toString());
        assertThat(body.get("title").asText()).isEqualTo("Complete Representation");
        assertThat(body.get("abstract").asText()).isEqualTo("Complete abstract");
        assertThat(body.get("level").asText()).isEqualTo("ADVANCED");
        assertThat(body.get("durationMinutes").asInt()).isEqualTo(50);
        assertThat(body.get("status").asText()).isEqualTo("SUBMITTED");
        assertThat(body.get("cfpId").asText()).isNotBlank();
        assertThat(body.get("eventId").asText()).isEqualTo(event.id.toString());
        assertThat(body.get("owner").size()).isEqualTo(2);
        assertThat(body.get("owner").get("id").asText()).isEqualTo(owner.id.toString());
        assertThat(body.get("owner").get("name").asText()).isEqualTo("Representation Owner");
        assertThat(body.get("speakers")).hasSize(1);
        assertThat(body.get("speakers").get(0).size()).isEqualTo(2);
        assertThat(body.get("speakers").get(0).get("id").asText()).isEqualTo(coSpeaker.id.toString());
        assertThat(body.get("speakers").get(0).get("name").asText()).isEqualTo("Representation Co Speaker");
        assertThat(body.get("draftId").asText()).isNotBlank();
        assertThat(body.has("createdAt")).isFalse();
        assertThat(body.has("updatedAt")).isFalse();
    }

    void representsEveryStatusWithExactName() {
        var coordinator = fixture.createUser("Status Coordinator", "status-coordinator@example.com", Role.COORDINATOR);
        var owner = fixture.createUser("Status Owner", "status-owner@example.com", Role.SPEAKER);
        var event = fixture.createEvent(coordinator);
        var cfp = fixture.createCfp(event, CfpStatus.OPEN);
        var statuses = ProposalStatus.values();

        for (var status : statuses) {
            var proposal = fixture.createProposal(owner, cfp, status.name() + " Proposal", status, Instant.now());

            var response = get(proposalPath(proposal.id), tokenFor(owner.email, Role.SPEAKER));

            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(jsonTree(response).get("status").asText()).isEqualTo(status.name());
        }
    }
}
