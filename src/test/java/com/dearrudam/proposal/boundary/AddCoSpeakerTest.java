package com.dearrudam.proposal.boundary;

import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_1;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_2;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_3;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_4;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_5;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_6;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_7;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_8;
import static com.dearrudam.proposal.boundary.ProposalApi.json;
import static com.dearrudam.proposal.boundary.ProposalApi.jsonTree;
import static com.dearrudam.proposal.boundary.ProposalApi.postJson;
import static com.dearrudam.proposal.boundary.ProposalApi.speakersPath;
import static com.dearrudam.proposal.boundary.ProposalApi.tokenFor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.cfp.entity.CfpStatus;
import com.dearrudam.proposal.ProposalRequirement.Rn;
import com.dearrudam.proposal.entity.Proposal;
import com.dearrudam.proposal.entity.ProposalStatus;
import com.dearrudam.user.entity.Role;
import com.dearrudam.user.entity.User;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.Instant;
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
class AddCoSpeakerTest {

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
    void addCoSpeaker(Rn requirement) {
        switch (requirement) {
            case R5_1 -> addsExistingUserAsCoSpeaker();
            case R5_2 -> rejectsDuplicateCoSpeaker();
            case R5_3 -> rejectsProposalOwnerAsCoSpeaker();
            case R5_4 -> respondsNotFoundForMissingUser();
            case R5_5 -> respondsNotFoundForMissingProposal();
            case R5_6 -> rejectsNonOwner();
            case R5_7 -> rejectsClosedCfp();
            case R5_8 -> rejectsCallersWhoAreNotAuthenticatedSpeakers();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R5_1), arguments(R5_2), arguments(R5_3), arguments(R5_4), arguments(R5_5),
                arguments(R5_6), arguments(R5_7), arguments(R5_8));
    }

    void addsExistingUserAsCoSpeaker() {
        var seed = seed(CfpStatus.OPEN);
        var coSpeaker = fixture.createUser("Co Speaker", "co-speaker@example.com", Role.SPEAKER);

        var response = postJson(speakersPath(seed.proposal().id), userJson(coSpeaker.id), tokenFor(seed.owner().email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(201);
        var body = jsonTree(response);
        assertThat(body.get("id").asText()).isEqualTo(seed.proposal().id.toString());
        assertThat(body.get("speakers")).hasSize(1);
        assertThat(body.get("speakers").get(0).get("id").asText()).isEqualTo(coSpeaker.id.toString());
        assertThat(body.get("speakers").get(0).get("name").asText()).isEqualTo("Co Speaker");
        assertThat(fixture.findSpeaker(seed.proposal().id, coSpeaker.id)).isPresent();
    }

    void rejectsDuplicateCoSpeaker() {
        var seed = seed(CfpStatus.OPEN);
        var coSpeaker = fixture.createUser("Duplicate Co Speaker", "duplicate-co-speaker@example.com", Role.SPEAKER);
        fixture.addSpeaker(seed.proposal(), coSpeaker);

        var response = postJson(speakersPath(seed.proposal().id), userJson(coSpeaker.id), tokenFor(seed.owner().email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("user already co-speaker");
        assertThat(fixture.countSpeakers(seed.proposal().id)).isEqualTo(1);
    }

    void rejectsProposalOwnerAsCoSpeaker() {
        var seed = seed(CfpStatus.OPEN);

        var response = postJson(speakersPath(seed.proposal().id), userJson(seed.owner().id), tokenFor(seed.owner().email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("user is proposal owner");
        assertThat(fixture.countSpeakers(seed.proposal().id)).isZero();
    }

    void respondsNotFoundForMissingUser() {
        var seed = seed(CfpStatus.OPEN);

        var response = postJson(speakersPath(seed.proposal().id), userJson(UUID.randomUUID()), tokenFor(seed.owner().email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("user not found");
        assertThat(fixture.countSpeakers(seed.proposal().id)).isZero();
    }

    void respondsNotFoundForMissingProposal() {
        var seed = seed(CfpStatus.OPEN);
        var coSpeaker = fixture.createUser("Missing Proposal Co Speaker", "missing-proposal-co-speaker@example.com", Role.SPEAKER);

        var response = postJson(speakersPath(UUID.randomUUID()), userJson(coSpeaker.id), tokenFor(seed.owner().email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("proposal not found");
    }

    void rejectsNonOwner() {
        var seed = seed(CfpStatus.OPEN);
        var other = fixture.createUser("Speaker Other", "speaker-other@example.com", Role.SPEAKER);
        var coSpeaker = fixture.createUser("Foreign Co Speaker", "foreign-co-speaker@example.com", Role.SPEAKER);

        var response = postJson(speakersPath(seed.proposal().id), userJson(coSpeaker.id), tokenFor(other.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("forbidden");
        assertThat(fixture.countSpeakers(seed.proposal().id)).isZero();
    }

    void rejectsClosedCfp() {
        var seed = seed(CfpStatus.CLOSED);
        var coSpeaker = fixture.createUser("Closed Co Speaker", "closed-co-speaker@example.com", Role.SPEAKER);

        var response = postJson(speakersPath(seed.proposal().id), userJson(coSpeaker.id), tokenFor(seed.owner().email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("cfp not open");
        assertThat(fixture.countSpeakers(seed.proposal().id)).isZero();
    }

    void rejectsCallersWhoAreNotAuthenticatedSpeakers() {
        var seed = seed(CfpStatus.OPEN);
        var coordinator = fixture.createUser("Speaker Access Coordinator", "speaker-access-coordinator@example.com", Role.COORDINATOR);
        var coSpeaker = fixture.createUser("Access Co Speaker", "access-co-speaker@example.com", Role.SPEAKER);
        var body = userJson(coSpeaker.id);

        var anonymous = postJson(speakersPath(seed.proposal().id), body);
        var invalidToken = postJson(speakersPath(seed.proposal().id), body, "not-a-token");
        var coordinatorOnly = postJson(speakersPath(seed.proposal().id), body, tokenFor(coordinator.email, Role.COORDINATOR));

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(invalidToken.statusCode()).isEqualTo(401);
        assertThat(coordinatorOnly.statusCode()).isEqualTo(403);
        for (var response : List.of(anonymous, invalidToken, coordinatorOnly)) {
            assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        }
        assertThat(fixture.countSpeakers(seed.proposal().id)).isZero();
    }

    Seed seed(CfpStatus status) {
        var coordinator = fixture.createUser("Speaker Coordinator", "speaker-coordinator@example.com", Role.COORDINATOR);
        var owner = fixture.createUser("Speaker Owner", "speaker-owner@example.com", Role.SPEAKER);
        var event = fixture.createEvent(coordinator);
        var cfp = fixture.createCfp(event, status);
        var proposal = fixture.createProposal(owner, cfp, "Speaking Proposal", ProposalStatus.SUBMITTED,
                Instant.parse("2026-03-15T10:00:00Z"));
        return new Seed(owner, proposal);
    }

    String userJson(UUID userId) {
        return json(Map.of("userId", userId.toString()));
    }

    record Seed(User owner, Proposal proposal) {
    }
}
