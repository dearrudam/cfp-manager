package com.dearrudam.event.boundary;

import static com.dearrudam.event.EventRequirement.Rn.R3_1;
import static com.dearrudam.event.EventRequirement.Rn.R3_2;
import static com.dearrudam.event.EventRequirement.Rn.R3_3;
import static com.dearrudam.event.EventRequirement.Rn.R3_4;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.event.EventRequirement.Rn;
import com.dearrudam.user.boundary.DatabaseCleaner;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import jakarta.inject.Inject;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class EventCreationResourceTest {

    static final String START = "2031-06-01T09:00:00Z";
    static final String END = "2031-06-03T18:00:00Z";

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void createEvent(Rn requirement) {
        switch (requirement) {
            case R3_1 -> createsEventOwnedByCaller();
            case R3_2 -> rejectsEndNotAfterStart();
            case R3_3 -> rejectsInvalidInput();
            case R3_4 -> rejectsCallersThatAreNotCoordinators();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R3_1, R3_2, R3_3, R3_4);
    }

    void createsEventOwnedByCaller() {
        var coordinatorId = EventApi.registerCoordinatorSucceeding("Carol", "carol@example.com", EventApi.VALID_PASSWORD);
        var token = EventApi.loginSucceeding("carol@example.com", EventApi.VALID_PASSWORD);

        var response = EventApi.createEvent(EventApi.eventBody("DevConf", "Developer conference", START, END), token);

        assertThat(response.statusCode()).isEqualTo(201);
        var json = response.jsonPath();
        assertThat(json.getLong("id")).isPositive();
        assertThat(json.getString("name")).isEqualTo("DevConf");
        assertThat(json.getString("description")).isEqualTo("Developer conference");
        assertThat(json.getString("startAt")).isEqualTo(START);
        assertThat(json.getString("endAt")).isEqualTo(END);
        assertThat(json.getLong("ownerId")).isEqualTo(coordinatorId);
        assertThat(json.getString("ownerName")).isEqualTo("Carol");
        assertThat(json.getString("createdAt")).isNotBlank();
        assertThat(EventApi.listEvents().jsonPath().getList("name", String.class)).containsExactly("DevConf");
    }

    void rejectsEndNotAfterStart() {
        var token = EventApi.coordinatorToken("Carol", "carol@example.com", EventApi.VALID_PASSWORD);

        var endBeforeStart = EventApi.createEvent(EventApi.eventBody("DevConf", "Developer conference", END, START), token);
        var endEqualToStart = EventApi.createEvent(EventApi.eventBody("JavaSummit", "Java conference", START, START), token);

        assertInvalidWindowRejection(endBeforeStart);
        assertInvalidWindowRejection(endEqualToStart);
        assertThat(EventApi.listEvents().jsonPath().getList("name", String.class)).isEmpty();
    }

    void assertInvalidWindowRejection(Response response) {
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("error")).isEqualTo("must be after startAt");
        assertThat(response.jsonPath().getString("field")).isEqualTo("endAt");
    }

    void rejectsInvalidInput() {
        var token = EventApi.coordinatorToken("Carol", "carol@example.com", EventApi.VALID_PASSWORD);

        assertValidationError(EventApi.eventBody("   ", "Developer conference", START, END), token, "name");
        assertValidationError(EventApi.eventBody("DevConf", "  ", START, END), token, "description");
        assertValidationError(EventApi.eventBody("DevConf", "Developer conference", null, END), token, "startAt");
        assertValidationError(EventApi.eventBody("DevConf", "Developer conference", START, null), token, "endAt");
        assertThat(EventApi.listEvents().jsonPath().getList("name", String.class)).isEmpty();
    }

    void rejectsCallersThatAreNotCoordinators() {
        var speaker = EventApi.speakerToken("Alice", "alice@example.com", EventApi.VALID_PASSWORD);
        var body = EventApi.eventBody("DevConf", "Developer conference", START, END);

        var anonymous = EventApi.createEvent(body);
        var invalidToken = EventApi.createEvent(body, "invalid-token");
        var speakerToken = EventApi.createEvent(body, speaker);

        assertThat(anonymous.statusCode()).isEqualTo(401);
        assertThat(anonymous.jsonPath().getString("error")).isEqualTo("unauthorized");
        assertThat(invalidToken.statusCode()).isEqualTo(401);
        assertThat(invalidToken.jsonPath().getString("error")).isEqualTo("unauthorized");
        assertThat(speakerToken.statusCode()).isEqualTo(403);
        assertThat(speakerToken.jsonPath().getString("error")).isEqualTo("forbidden");
        assertThat(EventApi.listEvents().jsonPath().getList("name", String.class)).isEmpty();
    }

    void assertValidationError(Map<String, Object> body, String token, String field) {
        var response = EventApi.createEvent(body, token);
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("error")).isNotBlank();
        assertThat(response.jsonPath().getString("field")).isEqualTo(field);
    }
}
