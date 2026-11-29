package com.dearrudam.event.boundary;

import static com.dearrudam.event.EventRequirement.Rn.R1_1;
import static com.dearrudam.event.EventRequirement.Rn.R1_2;
import static com.dearrudam.event.EventRequirement.Rn.R1_3;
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
class EventListingResourceTest {

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void listEvents(Rn requirement) {
        switch (requirement) {
            case R1_1 -> returnsEveryRegisteredEvent();
            case R1_2 -> ordersByScheduledStart();
            case R1_3 -> servesListingWithoutAuthentication();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R1_1, R1_2, R1_3);
    }

    void returnsEveryRegisteredEvent() {
        var carol = EventApi.coordinatorToken("Carol", "carol@example.com", EventApi.VALID_PASSWORD);
        var dan = EventApi.coordinatorToken("Dan", "dan@example.com", EventApi.VALID_PASSWORD);
        EventApi.createEventSucceeding(carol, "DevConf", "Developer conference", "2031-06-01T09:00:00Z", "2031-06-03T18:00:00Z");
        EventApi.createEventSucceeding(dan, "JavaSummit", "Java conference", "2031-09-10T09:00:00Z", "2031-09-12T18:00:00Z");

        var response = EventApi.listEvents();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("name", String.class)).containsExactlyInAnyOrder("DevConf", "JavaSummit");
    }

    void ordersByScheduledStart() {
        var token = EventApi.coordinatorToken("Carol", "carol@example.com", EventApi.VALID_PASSWORD);
        EventApi.createEventSucceeding(token, "Alpha", "Starts last", "2031-09-01T09:00:00Z", "2031-09-03T18:00:00Z");
        EventApi.createEventSucceeding(token, "Charlie", "Starts first", "2031-06-01T09:00:00Z", "2031-06-03T18:00:00Z");
        EventApi.createEventSucceeding(token, "Bravo", "Starts in the middle", "2031-07-01T09:00:00Z", "2031-07-03T18:00:00Z");

        var response = EventApi.listEvents();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("name", String.class)).containsExactly("Charlie", "Bravo", "Alpha");
    }

    void servesListingWithoutAuthentication() {
        var token = EventApi.coordinatorToken("Carol", "carol@example.com", EventApi.VALID_PASSWORD);
        EventApi.createEventSucceeding(token, "DevConf", "Developer conference", "2031-06-01T09:00:00Z", "2031-06-03T18:00:00Z");

        var response = EventApi.listEvents();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("name", String.class)).containsExactly("DevConf");
    }
}
