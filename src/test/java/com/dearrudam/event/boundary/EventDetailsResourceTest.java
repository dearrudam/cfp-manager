package com.dearrudam.event.boundary;

import static com.dearrudam.event.EventRequirement.Rn.R2_1;
import static com.dearrudam.event.EventRequirement.Rn.R2_2;
import static com.dearrudam.event.EventRequirement.Rn.R2_3;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.event.EventRequirement.Rn;
import com.dearrudam.user.boundary.DatabaseCleaner;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class EventDetailsResourceTest {

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void getEvent(Rn requirement) {
        switch (requirement) {
            case R2_1 -> returnsEventWithOwnerIdentity();
            case R2_2 -> rejectsUnknownEventIds();
            case R2_3 -> servesReadsWithoutAuthentication();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R2_1, R2_2, R2_3);
    }

    void returnsEventWithOwnerIdentity() {
        var coordinatorId = EventApi.registerCoordinatorSucceeding("Carol", "carol@example.com", EventApi.VALID_PASSWORD);
        var token = EventApi.loginSucceeding("carol@example.com", EventApi.VALID_PASSWORD);
        var eventId = EventApi.createEventSucceeding(
                token, "DevConf", "Developer conference", "2031-06-01T09:00:00Z", "2031-06-03T18:00:00Z");

        var response = EventApi.getEvent(eventId);

        assertThat(response.statusCode()).isEqualTo(200);
        var json = response.jsonPath();
        assertThat(json.getLong("id")).isEqualTo(eventId);
        assertThat(json.getString("name")).isEqualTo("DevConf");
        assertThat(json.getString("description")).isEqualTo("Developer conference");
        assertThat(json.getString("startAt")).isEqualTo("2031-06-01T09:00:00Z");
        assertThat(json.getString("endAt")).isEqualTo("2031-06-03T18:00:00Z");
        assertThat(json.getLong("ownerId")).isEqualTo(coordinatorId);
        assertThat(json.getString("ownerName")).isEqualTo("Carol");
        assertThat(json.getString("createdAt")).isNotBlank();
    }

    void rejectsUnknownEventIds() {
        var response = EventApi.getEvent(999);

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("error")).isEqualTo("event not found");
    }

    void servesReadsWithoutAuthentication() {
        var token = EventApi.coordinatorToken("Carol", "carol@example.com", EventApi.VALID_PASSWORD);
        var eventId = EventApi.createEventSucceeding(
                token, "DevConf", "Developer conference", "2031-06-01T09:00:00Z", "2031-06-03T18:00:00Z");

        var response = EventApi.getEvent(eventId);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getLong("id")).isEqualTo(eventId);
    }
}
