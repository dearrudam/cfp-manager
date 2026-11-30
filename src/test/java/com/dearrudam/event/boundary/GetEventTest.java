package com.dearrudam.event.boundary;

import static com.dearrudam.event.EventRequirement.Rn.R2_1;
import static com.dearrudam.event.EventRequirement.Rn.R2_2;
import static com.dearrudam.event.EventRequirement.Rn.R2_3;
import static com.dearrudam.event.boundary.EventApi.getJson;
import static com.dearrudam.event.boundary.EventApi.jsonTree;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.event.EventRequirement.Rn;
import com.dearrudam.user.boundary.UserTestFixture;
import com.dearrudam.user.entity.Role;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class GetEventTest {

    static final String EVENTS = "/api/v1/events/";
    static final Instant START_AT = Instant.parse("2027-02-10T10:00:00Z");
    static final Instant END_AT = Instant.parse("2027-02-10T12:00:00Z");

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
    void getEvent(Rn requirement) {
        switch (requirement) {
            case R2_1 -> returnsEventDetails();
            case R2_2 -> respondsNotFoundForUnknownEvent();
            case R2_3 -> servesEventReadWithoutAuthentication();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R2_1), arguments(R2_2), arguments(R2_3));
    }

    void returnsEventDetails() {
        var owner = users.create("Detail Owner", "detail-owner@example.com", Role.COORDINATOR);
        var event = events.create("Detailed Event", "A detailed description", owner, START_AT, END_AT);

        var response = getJson(EVENTS + event.id, Map.of(), null);

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.size()).isEqualTo(7);
        assertThat(body.get("id").asText()).isEqualTo(event.id.toString());
        assertThat(body.get("name").asText()).isEqualTo("Detailed Event");
        assertThat(body.get("description").asText()).isEqualTo("A detailed description");
        assertThat(body.get("startAt").asText()).isEqualTo(START_AT.toString());
        assertThat(body.get("endAt").asText()).isEqualTo(END_AT.toString());
        assertThat(body.get("ownerId").asText()).isEqualTo(owner.id.toString());
        assertThat(body.get("ownerName").asText()).isEqualTo("Detail Owner");
    }

    void respondsNotFoundForUnknownEvent() {
        var response = getJson(EVENTS + UUID.randomUUID(), Map.of(), null);

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(jsonTree(response).get("error").asText()).isNotBlank();
    }

    void servesEventReadWithoutAuthentication() {
        var owner = users.create("Public Owner", "public-owner@example.com", Role.COORDINATOR);
        var event = events.create("Public Event", owner, START_AT, END_AT);

        var response = getJson(EVENTS + event.id, Map.of(), null);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(jsonTree(response).get("id").asText()).isEqualTo(event.id.toString());
    }
}
