package com.dearrudam.event.boundary;

import static com.dearrudam.event.EventRequirement.Rn.R3_1;
import static com.dearrudam.event.EventRequirement.Rn.R3_2;
import static com.dearrudam.event.EventRequirement.Rn.R3_3;
import static com.dearrudam.event.EventRequirement.Rn.R3_4;
import static com.dearrudam.event.boundary.EventApi.eventJson;
import static com.dearrudam.event.boundary.EventApi.jsonTree;
import static com.dearrudam.event.boundary.EventApi.postJson;
import static com.dearrudam.event.boundary.EventApi.tokenFor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.event.EventRequirement.Rn;
import com.dearrudam.user.boundary.UserTestFixture;
import com.dearrudam.user.entity.Role;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class CreateEventTest {

    static final String EVENTS = "/api/v1/events";
    static final String START_AT = "2027-03-10T10:00:00Z";
    static final String END_AT = "2027-03-10T12:00:00Z";

    @Inject
    EventTestFixture events;

    @Inject
    UserTestFixture users;

    @BeforeEach
    void reset() {
        events.reset();
        users.reset();
    }

    @AfterEach
    void cleanUp() {
        events.reset();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void createEvent(Rn requirement) {
        switch (requirement) {
            case R3_1 -> createsEventOwnedByCoordinator();
            case R3_2 -> rejectsEndNotAfterStart();
            case R3_3 -> rejectsInvalidInput();
            case R3_4 -> rejectsCallersWhoAreNotAuthenticatedCoordinators();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R3_1), arguments(R3_2), arguments(R3_3), arguments(R3_4));
    }

    void createsEventOwnedByCoordinator() {
        var owner = users.create("Creating Owner", "creating-owner@example.com", Role.COORDINATOR);
        var token = tokenFor(owner.email, Role.COORDINATOR);

        var response = postJson(EVENTS, eventJson("Created Event", "Created description", START_AT, END_AT), token);

        assertThat(response.statusCode()).isEqualTo(201);
        var body = jsonTree(response);
        assertThat(body.size()).isEqualTo(7);
        assertThat(body.get("id").asText()).isNotBlank();
        assertThat(body.get("name").asText()).isEqualTo("Created Event");
        assertThat(body.get("description").asText()).isEqualTo("Created description");
        assertThat(body.get("startAt").asText()).isEqualTo(START_AT);
        assertThat(body.get("endAt").asText()).isEqualTo(END_AT);
        assertThat(body.get("ownerId").asText()).isEqualTo(owner.id.toString());
        assertThat(body.get("ownerName").asText()).isEqualTo("Creating Owner");
        assertThat(events.count()).isEqualTo(1);
        var stored = events.findById(UUID.fromString(body.get("id").asText())).orElseThrow();
        assertThat(stored.owner.id).isEqualTo(owner.id);
    }

    void rejectsEndNotAfterStart() {
        var owner = users.create("Time Owner", "time-owner@example.com", Role.COORDINATOR);
        var token = tokenFor(owner.email, Role.COORDINATOR);

        for (var endAt : List.of(START_AT, "2027-03-10T09:59:59Z")) {
            var response = postJson(EVENTS, eventJson("Invalid Time", "Valid description", START_AT, endAt), token);

            assertThat(response.statusCode()).isEqualTo(400);
            var body = jsonTree(response);
            assertThat(body.get("error").asText()).isNotBlank();
            assertThat(body.get("field").asText()).isEqualTo("endAt");
        }
        assertThat(events.count()).isZero();
    }

    void rejectsInvalidInput() {
        var owner = users.create("Validation Owner", "validation-owner@example.com", Role.COORDINATOR);
        var token = tokenFor(owner.email, Role.COORDINATOR);
        record InvalidInput(String name, String description, String startAt, String endAt, String expectedField) {
        }
        var cases = List.of(
                new InvalidInput(null, "Valid description", START_AT, END_AT, "name"),
                new InvalidInput(" ", "Valid description", START_AT, END_AT, "name"),
                new InvalidInput("Valid name", null, START_AT, END_AT, "description"),
                new InvalidInput("Valid name", " ", START_AT, END_AT, "description"),
                new InvalidInput("Valid name", "Valid description", null, END_AT, "startAt"),
                new InvalidInput("Valid name", "Valid description", START_AT, null, "endAt"));

        for (var invalid : cases) {
            var response = postJson(EVENTS,
                    eventJson(invalid.name(), invalid.description(), invalid.startAt(), invalid.endAt()), token);

            assertThat(response.statusCode()).isEqualTo(400);
            var body = jsonTree(response);
            assertThat(body.get("error").asText()).isNotBlank();
            assertThat(body.get("field").asText()).isEqualTo(invalid.expectedField());
        }
        assertThat(events.count()).isZero();
    }

    void rejectsCallersWhoAreNotAuthenticatedCoordinators() {
        var speaker = users.create("Speaker", "speaker@example.com", Role.SPEAKER);
        var payload = eventJson("Rejected Event", "Rejected description", START_AT, END_AT);

        var anonymous = postJson(EVENTS, payload);
        var invalidToken = postJson(EVENTS, payload, "not-a-token");
        var speakerToken = postJson(EVENTS, payload, tokenFor(speaker.email, Role.SPEAKER));

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(invalidToken.statusCode()).isEqualTo(401);
        assertThat(speakerToken.statusCode()).isEqualTo(403);
        for (var response : List.of(anonymous, invalidToken, speakerToken)) {
            assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        }
        assertThat(events.count()).isZero();
    }
}
