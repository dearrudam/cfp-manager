package com.dearrudam.evaluation.boundary;

import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_1;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_2;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_3;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_4;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_5;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_6;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_7;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_8;
import static com.dearrudam.evaluation.EvaluationRequirement.Rn.R1_9;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.evaluation.EvaluationRequirement.Rn;
import com.dearrudam.proposal.entity.ProposalStatus;
import com.dearrudam.user.entity.Role;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.smallrye.jwt.build.Jwt;
import jakarta.inject.Inject;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class SubmitEvaluationTest {

    static final ObjectMapper MAPPER = new ObjectMapper();

    @Inject
    EvaluationTestFixture fixture;

    @BeforeEach
    void reset() { fixture.reset(); }

    @AfterEach
    void cleanUp() { fixture.reset(); }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void submitEvaluation(Rn requirement) {
        switch (requirement) {
            case R1_1 -> recordsCommitteeEvaluation();
            case R1_2 -> rejectsUnauthenticatedCaller();
            case R1_3 -> rejectsNonCommitteeMember();
            case R1_4 -> rejectsAuthorAndCoAuthor();
            case R1_5 -> rejectsProposalNotUnderEvaluation();
            case R1_6 -> rejectsDuplicateEvaluation();
            case R1_7 -> respondsNotFoundForMissingProposal();
            case R1_8 -> rejectsInvalidScore();
            case R1_9 -> doesNotExposeEvaluationAlterationOrRemoval();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R1_1), arguments(R1_2), arguments(R1_3), arguments(R1_4), arguments(R1_5),
                arguments(R1_6), arguments(R1_7), arguments(R1_8), arguments(R1_9));
    }

    void recordsCommitteeEvaluation() {
        var seed = seed(ProposalStatus.EVAL);

        var response = post(seed.proposalId(), Map.of("score", 5), token(seed.evaluator().email));

        assertThat(response.statusCode()).isEqualTo(201);
        var body = json(response);
        assertThat(body.size()).isEqualTo(3);
        assertThat(body.get("id").asText()).isNotBlank();
        assertThat(body.get("proposalId").asText()).isEqualTo(seed.proposalId().toString());
        assertThat(body.get("score").asInt()).isEqualTo(5);
        assertThat(fixture.findEvaluation(seed.proposalId(), seed.evaluator().id)).isPresent();
    }

    void rejectsUnauthenticatedCaller() {
        var seed = seed(ProposalStatus.EVAL);
        var anonymous = post(seed.proposalId(), Map.of("score", 4), null);
        var invalid = post(seed.proposalId(), Map.of("score", 4), "bad-token");
        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(invalid.statusCode()).isEqualTo(401);
    }

    void rejectsNonCommitteeMember() {
        var seed = seed(ProposalStatus.EVAL);
        var outsider = fixture.user("Outsider", "outsider@example.com", Role.SPEAKER);
        var response = post(seed.proposalId(), Map.of("score", 4), token(outsider.email));
        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(fixture.countEvaluations()).isZero();
    }

    void rejectsAuthorAndCoAuthor() {
        var seed = seed(ProposalStatus.EVAL);
        fixture.member(seed.cfp(), seed.owner());
        fixture.member(seed.cfp(), seed.coSpeaker());
        var author = post(seed.proposalId(), Map.of("score", 4), token(seed.owner().email));
        var coAuthor = post(seed.proposalId(), Map.of("score", 4), token(seed.coSpeaker().email));
        assertThat(author.statusCode()).isEqualTo(403);
        assertThat(coAuthor.statusCode()).isEqualTo(403);
        assertThat(fixture.countEvaluations()).isZero();
    }

    void rejectsProposalNotUnderEvaluation() {
        var seed = seed(ProposalStatus.SUBMITTED);
        var response = post(seed.proposalId(), Map.of("score", 4), token(seed.evaluator().email));
        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(json(response).get("error").asText()).isEqualTo("proposal is not under evaluation");
    }

    void rejectsDuplicateEvaluation() {
        var seed = seed(ProposalStatus.EVAL);
        fixture.evaluation(fixture.findProposal(seed.proposalId()).orElseThrow(), seed.evaluator(), 3);
        var response = post(seed.proposalId(), Map.of("score", 4), token(seed.evaluator().email));
        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(json(response).get("error").asText()).isEqualTo("evaluation already exists");
    }

    void respondsNotFoundForMissingProposal() {
        var seed = seed(ProposalStatus.EVAL);
        var response = post(UUID.randomUUID(), Map.of("score", 4), token(seed.evaluator().email));
        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(json(response).get("error").asText()).isEqualTo("proposal not found");
    }

    void rejectsInvalidScore() {
        var seed = seed(ProposalStatus.EVAL);
        var bodies = List.of(Map.<String, Object>of(), Map.of("score", "4"), Map.of("score", 1.5),
                Map.of("score", 0), Map.of("score", 6));
        for (var body : bodies) {
            var response = post(seed.proposalId(), body, token(seed.evaluator().email));
            assertThat(response.statusCode()).isEqualTo(400);
            assertThat(json(response).get("field").asText()).isEqualTo("score");
        }
        assertThat(fixture.countEvaluations()).isZero();
    }

    void doesNotExposeEvaluationAlterationOrRemoval() {
        var seed = seed(ProposalStatus.EVAL);
        var recorded = fixture.evaluation(fixture.findProposal(seed.proposalId()).orElseThrow(), seed.evaluator(), 3);
        var auth = token(seed.evaluator().email);
        var put = given().contentType(ContentType.JSON).header("Authorization", "Bearer " + auth)
                .body(Map.of("score", 2)).put(path(seed.proposalId()));
        var delete = given().header("Authorization", "Bearer " + auth).delete(path(seed.proposalId()));
        assertThat(put.statusCode()).isIn(404, 405);
        assertThat(delete.statusCode()).isIn(404, 405);
        var persisted = fixture.findEvaluation(seed.proposalId(), seed.evaluator().id).orElseThrow();
        assertThat(persisted.id).isEqualTo(recorded.id);
        assertThat(persisted.score).isEqualTo(3);
    }

    Seed seed(ProposalStatus status) {
        var coordinator = fixture.user("Coordinator", "eval-coordinator@example.com", Role.COORDINATOR);
        var owner = fixture.user("Owner", "eval-owner@example.com", Role.SPEAKER);
        var coSpeaker = fixture.user("Co Speaker", "eval-co-speaker@example.com", Role.SPEAKER);
        var evaluator = fixture.user("Evaluator", "eval-evaluator@example.com", Role.SPEAKER);
        var cfp = fixture.openCfp(coordinator);
        var proposal = fixture.proposal(owner, cfp, status);
        fixture.coSpeaker(proposal, coSpeaker);
        fixture.member(cfp, evaluator);
        return new Seed(cfp, proposal.id, owner, coSpeaker, evaluator);
    }

    Response post(UUID proposalId, Map<String, ?> body, String token) {
        var request = given().contentType(ContentType.JSON).body(body);
        if (token != null) request.header("Authorization", "Bearer " + token);
        return request.post(path(proposalId));
    }

    String path(UUID proposalId) { return "/api/v1/proposals/" + proposalId + "/evaluations"; }

    String token(String email) { return Jwt.upn(email).groups(Set.of("SPEAKER")).issuer("c4p-manager").expiresIn(Duration.ofHours(1)).sign(); }

    JsonNode json(Response response) {
        try { return MAPPER.readTree(response.asString()); } catch (Exception exception) { throw new IllegalStateException(exception); }
    }

    record Seed(com.dearrudam.cfp.entity.Cfp cfp, UUID proposalId, com.dearrudam.user.entity.User owner,
            com.dearrudam.user.entity.User coSpeaker, com.dearrudam.user.entity.User evaluator) {
    }
}
