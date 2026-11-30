package com.dearrudam.cfp.boundary;

import static com.dearrudam.cfp.CfpRequirement.Rn.R2_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R2_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R2_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R2_4;
import static com.dearrudam.cfp.CfpRequirement.Rn.R2_5;
import static com.dearrudam.cfp.CfpRequirement.Rn.R2_6;
import static com.dearrudam.cfp.CfpRequirement.Rn.R2_7;
import static com.dearrudam.cfp.boundary.CfpApi.cfpPath;
import static com.dearrudam.cfp.boundary.CfpApi.deadlineJson;
import static com.dearrudam.cfp.boundary.CfpApi.postJson;
import static com.dearrudam.cfp.boundary.CfpApi.jsonTree;
import static com.dearrudam.cfp.boundary.CfpApi.post;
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
class CreateCfpTest {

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
    void createCfp(Rn requirement) {
        switch (requirement) {
            case R2_1 -> createsClosedCfpForOwner();
            case R2_2 -> rejectsCreationWhenCfpAlreadyExists();
            case R2_3 -> respondsNotFoundForUnknownEvent();
            case R2_4 -> rejectsNonOwner();
            case R2_5 -> rejectsUnauthenticatedCaller();
            case R2_6 -> defaultsDeadlineToEventStart();
            case R2_7 -> rejectsInvalidDeadline();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R2_1), arguments(R2_2), arguments(R2_3), arguments(R2_4), arguments(R2_5),
                arguments(R2_6), arguments(R2_7));
    }

    void createsClosedCfpForOwner() {
        var owner = fixture.createUser("Create Owner", "create-owner@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);

        var deadline = Instant.parse("2027-03-01T23:59:59Z");

        var response = postJson(cfpPath(event.id), deadlineJson(deadline.toString()), tokenFor(owner.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(201);
        var body = jsonTree(response);
        assertThat(body.size()).isEqualTo(5);
        assertThat(body.get("submissionDeadline").asText()).isEqualTo(deadline.toString());
        assertThat(body.get("acceptingSubmissions").asBoolean()).isFalse();
        assertThat(body.get("id").asText()).isNotBlank();
        assertThat(body.get("eventId").asText()).isEqualTo(event.id.toString());
        assertThat(body.get("status").asText()).isEqualTo("CLOSED");
        var cfp = fixture.findCfp(UUID.fromString(body.get("id").asText())).orElseThrow();
        assertThat(cfp.status).isEqualTo(CfpStatus.CLOSED);
        assertThat(cfp.openedAt).isNull();
        assertThat(cfp.closedAt).isNull();
        assertThat(cfp.submissionDeadline).isEqualTo(deadline);
        assertThat(fixture.countCfps()).isEqualTo(1);
    }

    void rejectsCreationWhenCfpAlreadyExists() {
        var owner = fixture.createUser("Conflict Owner", "conflict-owner@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);
        fixture.createCfp(event);

        var response = post(cfpPath(event.id), tokenFor(owner.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("cfp already exists");
        assertThat(fixture.countCfps()).isEqualTo(1);
    }

    void respondsNotFoundForUnknownEvent() {
        var owner = fixture.createUser("Missing Event Owner", "missing-event-owner@example.com", Role.COORDINATOR);

        var response = post(cfpPath(UUID.randomUUID()), tokenFor(owner.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("event not found");
        assertThat(fixture.countCfps()).isZero();
    }

    void rejectsNonOwner() {
        var owner = fixture.createUser("Real Owner", "real-owner@example.com", Role.COORDINATOR);
        var caller = fixture.createUser("Other Coordinator", "other-coordinator@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);

        var response = post(cfpPath(event.id), tokenFor(caller.email, Role.COORDINATOR));

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(jsonTree(response).get("error").asText()).isEqualTo("forbidden");
        assertThat(fixture.countCfps()).isZero();
    }

    void rejectsUnauthenticatedCaller() {
        var owner = fixture.createUser("Unauthenticated Owner", "unauthenticated-owner@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);

        var anonymous = post(cfpPath(event.id));
        var invalidToken = post(cfpPath(event.id), "not-a-token");

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(invalidToken.statusCode()).isEqualTo(401);
        for (var response : List.of(anonymous, invalidToken)) {
            assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        }
        assertThat(fixture.countCfps()).isZero();
    }

    void defaultsDeadlineToEventStart() {
        var owner = fixture.createUser("Default Deadline Owner", "default-deadline-owner@example.com", Role.COORDINATOR);
        var token = tokenFor(owner.email, Role.COORDINATOR);
        var withoutBody = fixture.createEvent("Without Body", owner);
        var emptyBody = fixture.createEvent("Empty Body", owner);
        var nullDeadline = fixture.createEvent("Null Deadline", owner);

        var responses = List.of(
                post(cfpPath(withoutBody.id), token),
                postJson(cfpPath(emptyBody.id), "{}", token),
                postJson(cfpPath(nullDeadline.id), deadlineJson(null), token));

        for (var response : responses) {
            assertThat(response.statusCode()).isEqualTo(201);
            var body = jsonTree(response);
            assertThat(body.get("submissionDeadline").asText()).isEqualTo(CfpTestFixture.EVENT_START.toString());
            var cfp = fixture.findCfp(UUID.fromString(body.get("id").asText())).orElseThrow();
            assertThat(cfp.submissionDeadline).isEqualTo(CfpTestFixture.EVENT_START);
        }
    }

    void rejectsInvalidDeadline() {
        var owner = fixture.createUser("Invalid Deadline Owner", "invalid-deadline-owner@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);
        var token = tokenFor(owner.email, Role.COORDINATOR);
        var afterEventStart = CfpTestFixture.EVENT_START.plusSeconds(1).toString();

        for (var invalid : List.<Object>of("not-an-instant", "", 1234, List.of(), afterEventStart)) {
            var response = postJson(cfpPath(event.id), deadlineJson(invalid), token);

            assertThat(response.statusCode()).as("deadline %s", invalid).isEqualTo(400);
            var body = jsonTree(response);
            assertThat(body.get("field").asText()).isEqualTo("submissionDeadline");
            assertThat(body.get("error").asText()).isNotBlank();
        }
        assertThat(fixture.countCfps()).isZero();
    }
}
