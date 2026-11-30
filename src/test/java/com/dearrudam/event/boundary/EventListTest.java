package com.dearrudam.event.boundary;

import static com.dearrudam.event.EventRequirement.Rn.R1_1;
import static com.dearrudam.event.EventRequirement.Rn.R1_2;
import static com.dearrudam.event.EventRequirement.Rn.R1_3;
import static com.dearrudam.event.EventRequirement.Rn.R1_4;
import static com.dearrudam.event.EventRequirement.Rn.R1_5;
import static com.dearrudam.event.EventRequirement.Rn.R1_6;
import static com.dearrudam.event.boundary.EventApi.getJson;
import static com.dearrudam.event.boundary.EventApi.jsonTree;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.event.EventRequirement.Rn;
import com.dearrudam.user.boundary.UserTestFixture;
import com.dearrudam.user.entity.Role;
import com.dearrudam.user.entity.User;
import com.fasterxml.jackson.databind.JsonNode;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class EventListTest {

    static final String EVENTS = "/api/v1/events";
    static final Instant FIRST_START = Instant.parse("2027-01-10T10:00:00Z");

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
    void listEvents(Rn requirement) {
        switch (requirement) {
            case R1_1 -> returnsEventPage();
            case R1_2 -> ordersByScheduledStartBeforePaginating();
            case R1_3 -> servesListingWithoutAuthentication();
            case R1_4 -> appliesPaginationDefaults();
            case R1_5 -> reportsPaginationTotals();
            case R1_6 -> returnsEmptyItemsBeyondLastPage();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R1_1), arguments(R1_2), arguments(R1_3), arguments(R1_4), arguments(R1_5),
                arguments(R1_6));
    }

    void returnsEventPage() {
        var owner = coordinator();
        var first = events.create("First Event", owner, FIRST_START, FIRST_START.plusSeconds(7_200));
        events.create("Second Event", owner, FIRST_START.plusSeconds(86_400), FIRST_START.plusSeconds(93_600));

        var response = getJson(EVENTS, Map.of("page", "1", "size", "1"), null);

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("page").asInt()).isEqualTo(1);
        assertThat(body.get("size").asInt()).isEqualTo(1);
        assertThat(body.get("totalItems").asLong()).isEqualTo(2);
        assertThat(body.get("totalPages").asLong()).isEqualTo(2);
        var item = body.get("items").get(0);
        assertThat(item.size()).isEqualTo(4);
        assertThat(item.get("id").asText()).isEqualTo(first.id.toString());
        assertThat(item.get("name").asText()).isEqualTo("First Event");
        assertThat(item.get("startAt").asText()).isEqualTo(first.startAt.toString());
        assertThat(item.get("endAt").asText()).isEqualTo(first.endAt.toString());
    }

    void ordersByScheduledStartBeforePaginating() {
        var owner = coordinator();
        events.create("Later", owner, FIRST_START.plusSeconds(7_200), FIRST_START.plusSeconds(10_800));
        events.create("Earliest", owner, FIRST_START, FIRST_START.plusSeconds(3_600));
        events.create("Middle", owner, FIRST_START.plusSeconds(3_600), FIRST_START.plusSeconds(7_200));

        var response = getJson(EVENTS, Map.of("size", "2"), null);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(itemNames(jsonTree(response))).containsExactly("Earliest", "Middle");
    }

    void servesListingWithoutAuthentication() {
        events.create("Public Event", coordinator(), FIRST_START, FIRST_START.plusSeconds(3_600));

        var response = getJson(EVENTS);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(jsonTree(response).get("items").size()).isEqualTo(1);
    }

    void appliesPaginationDefaults() {
        record QueryInput(String page, String size, int expectedPage, int expectedSize) {
        }
        var cases = List.of(
                new QueryInput(null, null, 1, 10),
                new QueryInput("", "", 1, 10),
                new QueryInput("abc", "5", 1, 5),
                new QueryInput("2", "xyz", 2, 10),
                new QueryInput("0", "-3", 1, 10),
                new QueryInput("2", "3", 2, 3));

        for (var queryInput : cases) {
            var query = new LinkedHashMap<String, String>();
            if (queryInput.page() != null) {
                query.put("page", queryInput.page());
            }
            if (queryInput.size() != null) {
                query.put("size", queryInput.size());
            }

            var response = getJson(EVENTS, query, null);

            assertThat(response.statusCode()).isEqualTo(200);
            var body = jsonTree(response);
            assertThat(body.get("page").asInt()).isEqualTo(queryInput.expectedPage());
            assertThat(body.get("size").asInt()).isEqualTo(queryInput.expectedSize());
        }
    }

    void reportsPaginationTotals() {
        var owner = coordinator();
        createMany(owner, 11);

        var response = getJson(EVENTS, Map.of("size", "5"), null);

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("items").size()).isEqualTo(5);
        assertThat(body.get("page").asInt()).isEqualTo(1);
        assertThat(body.get("size").asInt()).isEqualTo(5);
        assertThat(body.get("totalItems").asLong()).isEqualTo(11);
        assertThat(body.get("totalPages").asLong()).isEqualTo(3);

        events.reset();
        var emptyResponse = getJson(EVENTS);

        assertThat(emptyResponse.statusCode()).isEqualTo(200);
        var emptyBody = jsonTree(emptyResponse);
        assertThat(emptyBody.get("items").size()).isZero();
        assertThat(emptyBody.get("totalItems").asLong()).isZero();
        assertThat(emptyBody.get("totalPages").asLong()).isZero();
    }

    void returnsEmptyItemsBeyondLastPage() {
        var owner = coordinator();
        events.create("One", owner, FIRST_START, FIRST_START.plusSeconds(3_600));
        events.create("Two", owner, FIRST_START.plusSeconds(3_600), FIRST_START.plusSeconds(7_200));

        var response = getJson(EVENTS, Map.of("page", "3", "size", "2"), null);

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("items").size()).isZero();
        assertThat(body.get("page").asInt()).isEqualTo(3);
        assertThat(body.get("size").asInt()).isEqualTo(2);
        assertThat(body.get("totalItems").asLong()).isEqualTo(2);
        assertThat(body.get("totalPages").asLong()).isEqualTo(1);
    }

    User coordinator() {
        return users.create("Event Owner", "owner@example.com", Role.COORDINATOR);
    }

    void createMany(User owner, int count) {
        for (var index = 0; index < count; index++) {
            var startAt = FIRST_START.plusSeconds(index * 3_600L);
            events.create("Event %02d".formatted(index), owner, startAt, startAt.plusSeconds(3_600));
        }
    }

    static List<String> itemNames(JsonNode body) {
        return body.get("items").findValuesAsText("name");
    }
}
