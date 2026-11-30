package com.dearrudam.cfp.boundary;

import static com.dearrudam.cfp.CfpRequirement.Rn.R8_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R8_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R8_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R8_4;
import static com.dearrudam.cfp.CfpRequirement.Rn.R8_5;
import static com.dearrudam.cfp.boundary.CfpApi.cfpPath;
import static com.dearrudam.cfp.boundary.CfpApi.deadlineJson;
import static com.dearrudam.cfp.boundary.CfpApi.jsonTree;
import static com.dearrudam.cfp.boundary.CfpApi.put;
import static com.dearrudam.cfp.boundary.CfpApi.putJson;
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
class UpdateDeadlineTest {

    static final Instant NEW_DEADLINE = Instant.parse("2027-03-20T23:59:00Z");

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
    void updateDeadline(Rn requirement) {
        switch (requirement) {
            case R8_1 -> replacesDeadline();
            case R8_2 -> rejectsInvalidDeadline();
            case R8_3 -> respondsNotFoundForMissingEventOrCfp();
            case R8_4 -> rejectsNonOwner();
            case R8_5 -> rejectsUnauthenticatedCaller();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R8_1), arguments(R8_2), arguments(R8_3), arguments(R8_4), arguments(R8_5));
    }

    void replacesDeadline() {
        var owner = fixture.createUser("Update Owner", "update-owner@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);
        var openedAt = Instant.parse("2026-10-01T10:00:00Z");
        var cfp = fixture.createCfp(event, CfpStatus.OPEN, openedAt, null);

        var response = putJson(cfpPath(event.id), deadlineJson(NEW_DEADLINE.toString()), tokenFor(owner.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.size()).isEqualTo(6);
        assertThat(body.get("id").asText()).isEqualTo(cfp.id.toString());
        assertThat(body.get("eventId").asText()).isEqualTo(event.id.toString());
        assertThat(body.get("status").asText()).isEqualTo("OPEN");
        assertThat(body.get("submissionDeadline").asText()).isEqualTo(NEW_DEADLINE.toString());
        assertThat(body.get("acceptingSubmissions").asBoolean()).isTrue();
        assertThat(body.get("openedAt").asText()).isEqualTo(openedAt.toString());
        var persisted = fixture.findCfp(cfp.id).orElseThrow();
        assertThat(persisted.submissionDeadline).isEqualTo(NEW_DEADLINE);
        assertThat(persisted.status).isEqualTo(CfpStatus.OPEN);
    }

    void rejectsInvalidDeadline() {
        var owner = fixture.createUser("Invalid Update Owner", "invalid-update-owner@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);
        var token = tokenFor(owner.email, Role.COORDINATOR);
        var afterEventStart = CfpTestFixture.EVENT_START.plusSeconds(1).toString();
        var invalidBodies = List.of("{}", deadlineJson(null), deadlineJson("not-an-instant"), deadlineJson(""),
                deadlineJson(1234), deadlineJson(List.of()), deadlineJson(afterEventStart),
                deadlineJson(NEW_DEADLINE.toString()) + "{}");

        for (var body : invalidBodies) {
            var response = putJson(cfpPath(event.id), body, token);

            assertThat(response.statusCode()).as("body %s", body).isEqualTo(400);
            assertThat(jsonTree(response).get("field").asText()).isEqualTo("submissionDeadline");
        }
        var missingBody = put(cfpPath(event.id), token);
        assertThat(missingBody.statusCode()).isEqualTo(400);
        assertThat(jsonTree(missingBody).get("field").asText()).isEqualTo("submissionDeadline");
        assertThat(fixture.findCfp(cfp.id).orElseThrow().submissionDeadline).isEqualTo(CfpTestFixture.EVENT_START);
    }

    void respondsNotFoundForMissingEventOrCfp() {
        var owner = fixture.createUser("Missing Update Owner", "missing-update-owner@example.com", Role.COORDINATOR);
        var token = tokenFor(owner.email, Role.COORDINATOR);
        var body = deadlineJson(NEW_DEADLINE.toString());

        var missingEvent = putJson(cfpPath(UUID.randomUUID()), body, token);

        assertThat(missingEvent.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingEvent).get("error").asText()).isEqualTo("event not found");

        var event = fixture.createEvent(owner);

        var missingCfp = putJson(cfpPath(event.id), body, token);

        assertThat(missingCfp.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingCfp).get("error").asText()).isEqualTo("cfp not found");
    }

    void rejectsNonOwner() {
        var owner = fixture.createUser("Update Real Owner", "update-real-owner@example.com", Role.COORDINATOR);
        var caller = fixture.createUser("Update Other Coordinator", "update-other-coordinator@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);

        var response = putJson(cfpPath(event.id), deadlineJson(NEW_DEADLINE.toString()), tokenFor(caller.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("forbidden");
        assertThat(fixture.findCfp(cfp.id).orElseThrow().submissionDeadline).isEqualTo(CfpTestFixture.EVENT_START);
    }

    void rejectsUnauthenticatedCaller() {
        var owner = fixture.createUser("Unauthenticated Update Owner", "unauthenticated-update-owner@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);
        var body = deadlineJson(NEW_DEADLINE.toString());

        var anonymous = putJson(cfpPath(event.id), body, null);
        var invalidToken = putJson(cfpPath(event.id), body, "not-a-token");

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(invalidToken.statusCode()).isEqualTo(401);
        for (var response : List.of(anonymous, invalidToken)) {
            assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        }
        assertThat(fixture.findCfp(cfp.id).orElseThrow().submissionDeadline).isEqualTo(CfpTestFixture.EVENT_START);
    }
}
