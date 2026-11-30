package com.dearrudam.proposal.boundary;

import static com.dearrudam.proposal.ProposalRequirement.Rn.R2_1;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R2_2;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R2_3;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R2_4;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R2_5;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R2_6;
import static com.dearrudam.proposal.boundary.ProposalApi.MINE;
import static com.dearrudam.proposal.boundary.ProposalApi.get;
import static com.dearrudam.proposal.boundary.ProposalApi.jsonTree;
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
import java.util.Map;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class ListMyProposalsTest {

    static final Instant BASE = Instant.parse("2026-02-01T10:00:00Z");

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
    void listMyProposals(Rn requirement) {
        switch (requirement) {
            case R2_1 -> returnsOnlyCallerProposals();
            case R2_2 -> rejectsCallersWhoAreNotAuthenticatedSpeakers();
            case R2_3 -> ordersMostRecentlyCreatedFirstBeforePaginating();
            case R2_4 -> appliesPaginationDefaults();
            case R2_5 -> reportsCallerPaginationTotals();
            case R2_6 -> returnsEmptyItemsBeyondLastPage();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R2_1), arguments(R2_2), arguments(R2_3), arguments(R2_4), arguments(R2_5),
                arguments(R2_6));
    }

    void returnsOnlyCallerProposals() {
        var data = seedSpeakerPair();
        fixture.createProposal(data.owner(), data.cfp(), "Newer Owned", ProposalStatus.SUBMITTED, BASE.plusSeconds(20));
        var expected = fixture.createProposal(data.owner(), data.cfp(), "Owned", ProposalStatus.SUBMITTED, BASE.plusSeconds(10));
        fixture.createProposal(data.other(), data.cfp(), "Other", ProposalStatus.SUBMITTED, BASE.plusSeconds(30));

        var response = get(MINE, tokenFor(data.owner().email, Role.SPEAKER), Map.of("page", "2", "size", "1"));

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("items")).hasSize(1);
        assertThat(body.get("page").asInt()).isEqualTo(2);
        assertThat(body.get("size").asInt()).isEqualTo(1);
        assertThat(body.get("totalItems").asLong()).isEqualTo(2);
        assertThat(body.get("items").get(0).get("id").asText()).isEqualTo(expected.id.toString());
        assertThat(body.get("items").get(0).get("owner").get("id").asText()).isEqualTo(data.owner().id.toString());
    }

    void rejectsCallersWhoAreNotAuthenticatedSpeakers() {
        var data = seedSpeakerPair();
        var coordinator = fixture.createUser("List Coordinator", "list-coordinator@example.com", Role.COORDINATOR);

        var anonymous = get(MINE);
        var invalidToken = get(MINE, "not-a-token");
        var coordinatorOnly = get(MINE, tokenFor(coordinator.email, Role.COORDINATOR));

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(invalidToken.statusCode()).isEqualTo(401);
        assertThat(coordinatorOnly.statusCode()).isEqualTo(403);
        for (var response : List.of(anonymous, invalidToken, coordinatorOnly)) {
            assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        }
    }

    void ordersMostRecentlyCreatedFirstBeforePaginating() {
        var data = seedSpeakerPair();
        fixture.createProposal(data.owner(), data.cfp(), "Old", ProposalStatus.SUBMITTED, BASE.plusSeconds(1));
        fixture.createProposal(data.owner(), data.cfp(), "Newest", ProposalStatus.SUBMITTED, BASE.plusSeconds(3));
        fixture.createProposal(data.owner(), data.cfp(), "Middle", ProposalStatus.SUBMITTED, BASE.plusSeconds(2));
        var token = tokenFor(data.owner().email, Role.SPEAKER);

        var first = jsonTree(get(MINE, token, Map.of("page", "1", "size", "2")));
        var second = jsonTree(get(MINE, token, Map.of("page", "2", "size", "2")));

        assertThat(titles(first)).containsExactly("Newest", "Middle");
        assertThat(titles(second)).containsExactly("Old");
    }

    void appliesPaginationDefaults() {
        var data = seedSpeakerPair();
        for (var index = 1; index <= 11; index++) {
            fixture.createProposal(data.owner(), data.cfp(), "Proposal " + index, ProposalStatus.SUBMITTED, BASE.plusSeconds(index));
        }
        var token = tokenFor(data.owner().email, Role.SPEAKER);
        record QueryCase(Map<String, String> query, int page, int size) {
        }
        var cases = List.of(
                new QueryCase(Map.of(), 1, 10),
                new QueryCase(Map.of("page", "", "size", ""), 1, 10),
                new QueryCase(Map.of("page", "abc", "size", "abc"), 1, 10),
                new QueryCase(Map.of("page", "0", "size", "0"), 1, 10),
                new QueryCase(Map.of("page", "-2", "size", "-5"), 1, 10),
                new QueryCase(Map.of("page", "2", "size", "invalid"), 2, 10));

        for (var queryCase : cases) {
            var body = jsonTree(get(MINE, token, queryCase.query()));
            assertThat(body.get("page").asInt()).isEqualTo(queryCase.page());
            assertThat(body.get("size").asInt()).isEqualTo(queryCase.size());
        }
    }

    void reportsCallerPaginationTotals() {
        var data = seedSpeakerPair();
        var empty = fixture.createUser("Empty", "empty-proposals@example.com", Role.SPEAKER);
        for (var index = 1; index <= 3; index++) {
            fixture.createProposal(data.owner(), data.cfp(), "Owned " + index, ProposalStatus.SUBMITTED, BASE.plusSeconds(index));
        }
        for (var index = 1; index <= 5; index++) {
            fixture.createProposal(data.other(), data.cfp(), "Other " + index, ProposalStatus.SUBMITTED, BASE.plusSeconds(100 + index));
        }

        var body = jsonTree(get(MINE, tokenFor(data.owner().email, Role.SPEAKER), Map.of("page", "1", "size", "2")));
        assertThat(body.get("items")).hasSize(2);
        assertThat(body.get("totalItems").asLong()).isEqualTo(3);
        assertThat(body.get("totalPages").asLong()).isEqualTo(2);

        var emptyBody = jsonTree(get(MINE, tokenFor(empty.email, Role.SPEAKER)));
        assertThat(emptyBody.get("items")).isEmpty();
        assertThat(emptyBody.get("totalItems").asLong()).isZero();
        assertThat(emptyBody.get("totalPages").asLong()).isZero();
    }

    void returnsEmptyItemsBeyondLastPage() {
        var data = seedSpeakerPair();
        for (var index = 1; index <= 3; index++) {
            fixture.createProposal(data.owner(), data.cfp(), "Owned " + index, ProposalStatus.SUBMITTED, BASE.plusSeconds(index));
        }

        var response = get(MINE, tokenFor(data.owner().email, Role.SPEAKER), Map.of("page", "4", "size", "2"));

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("items")).isEmpty();
        assertThat(body.get("page").asInt()).isEqualTo(4);
        assertThat(body.get("size").asInt()).isEqualTo(2);
        assertThat(body.get("totalItems").asLong()).isEqualTo(3);
        assertThat(body.get("totalPages").asLong()).isEqualTo(2);
    }

    Seed seedSpeakerPair() {
        var coordinator = fixture.createUser("Coordinator", "proposal-list-coordinator@example.com", Role.COORDINATOR);
        var owner = fixture.createUser("Owner", "proposal-list-owner@example.com", Role.SPEAKER);
        var other = fixture.createUser("Other", "proposal-list-other@example.com", Role.SPEAKER);
        var event = fixture.createEvent(coordinator);
        var cfp = fixture.createCfp(event, CfpStatus.OPEN);
        return new Seed(owner, other, cfp);
    }

    List<String> titles(com.fasterxml.jackson.databind.JsonNode body) {
        return StreamSupport.stream(body.get("items").spliterator(), false)
                .map(item -> item.get("title").asText())
                .toList();
    }

    record Seed(com.dearrudam.user.entity.User owner, com.dearrudam.user.entity.User other,
            com.dearrudam.cfp.entity.Cfp cfp) {
    }
}
