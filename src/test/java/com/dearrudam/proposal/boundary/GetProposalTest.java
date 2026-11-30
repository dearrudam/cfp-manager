package com.dearrudam.proposal.boundary;

import static com.dearrudam.proposal.ProposalRequirement.Rn.R3_1;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R3_2;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R3_3;
import static com.dearrudam.proposal.boundary.ProposalApi.get;
import static com.dearrudam.proposal.boundary.ProposalApi.jsonTree;
import static com.dearrudam.proposal.boundary.ProposalApi.proposalPath;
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
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class GetProposalTest {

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
    void getProposal(Rn requirement) {
        switch (requirement) {
            case R3_1 -> returnsProposalToAnyAuthenticatedCaller();
            case R3_2 -> rejectsUnauthenticatedCaller();
            case R3_3 -> respondsNotFoundForMissingProposal();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R3_1), arguments(R3_2), arguments(R3_3));
    }

    void returnsProposalToAnyAuthenticatedCaller() {
        var coordinator = fixture.createUser("Get Coordinator", "get-coordinator@example.com", Role.COORDINATOR);
        var owner = fixture.createUser("Get Owner", "get-owner@example.com", Role.SPEAKER);
        var reader = fixture.createUser("Get Reader", "get-reader@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(coordinator);
        var cfp = fixture.createCfp(event, CfpStatus.OPEN);
        var proposal = fixture.createProposal(owner, cfp, "Readable", ProposalStatus.SUBMITTED, Instant.parse("2026-03-01T10:00:00Z"));

        var response = get(proposalPath(proposal.id), tokenFor(reader.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("id").asText()).isEqualTo(proposal.id.toString());
        assertThat(body.get("title").asText()).isEqualTo("Readable");
        assertThat(body.get("status").asText()).isEqualTo("SUBMITTED");
        assertThat(body.get("owner").get("id").asText()).isEqualTo(owner.id.toString());
    }

    void rejectsUnauthenticatedCaller() {
        var coordinator = fixture.createUser("Unauth Get Coordinator", "unauth-get-coordinator@example.com", Role.COORDINATOR);
        var owner = fixture.createUser("Unauth Get Owner", "unauth-get-owner@example.com", Role.SPEAKER);
        var event = fixture.createEvent(coordinator);
        var cfp = fixture.createCfp(event, CfpStatus.OPEN);
        var proposal = fixture.createProposal(owner, cfp, "Protected", ProposalStatus.SUBMITTED, Instant.now());

        var anonymous = get(proposalPath(proposal.id));
        var invalidToken = get(proposalPath(proposal.id), "not-a-token");

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(invalidToken.statusCode()).isEqualTo(401);
        for (var response : List.of(anonymous, invalidToken)) {
            assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        }
    }

    void respondsNotFoundForMissingProposal() {
        var reader = fixture.createUser("Missing Reader", "missing-reader@example.com", Role.SPEAKER);

        var response = get(proposalPath(UUID.randomUUID()), tokenFor(reader.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("proposal not found");
    }
}
