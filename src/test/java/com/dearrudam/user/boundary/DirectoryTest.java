package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R3_1;
import static com.dearrudam.user.UserRequirement.Rn.R3_2;
import static com.dearrudam.user.UserRequirement.Rn.R3_3;
import static com.dearrudam.user.UserRequirement.Rn.R3_4;
import static com.dearrudam.user.UserRequirement.Rn.R3_5;
import static com.dearrudam.user.UserRequirement.Rn.R3_6;
import static com.dearrudam.user.UserRequirement.Rn.R3_7;
import static com.dearrudam.user.UserRequirement.Rn.R4_1;
import static com.dearrudam.user.UserRequirement.Rn.R4_2;
import static com.dearrudam.user.UserRequirement.Rn.R4_3;
import static com.dearrudam.user.UserRequirement.Rn.R4_4;
import static com.dearrudam.user.UserRequirement.Rn.R4_5;
import static com.dearrudam.user.UserRequirement.Rn.R4_6;
import static com.dearrudam.user.UserRequirement.Rn.R4_7;
import static com.dearrudam.user.boundary.UserApi.getJson;
import static com.dearrudam.user.boundary.UserApi.jsonTree;
import static com.dearrudam.user.boundary.UserApi.tokenFor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.user.UserRequirement.Rn;
import com.dearrudam.user.entity.Role;
import com.fasterxml.jackson.databind.JsonNode;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class DirectoryTest {

    static final String SPEAKERS = "/api/v1/speakers";
    static final String COORDINATORS = "/api/v1/coordinators";

    @Inject
    UserTestFixture fixture;

    @BeforeEach
    void reset() {
        fixture.reset();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("speakerRequirements")
    void listSpeakers(Rn requirement) {
        switch (requirement) {
            case R3_1 -> returnsSpeakerPage();
            case R3_2 -> excludesCallerFromSpeakers();
            case R3_3 -> exposesOnlySpeakerSummaryFields();
            case R3_4 -> ordersSpeakersByDisplayName();
            case R3_5 -> appliesSpeakerPaginationDefaults();
            case R3_6 -> reportsSpeakerPaginationTotals();
            case R3_7 -> returnsEmptySpeakerItemsBeyondLastPage();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("coordinatorRequirements")
    void listCoordinators(Rn requirement) {
        switch (requirement) {
            case R4_1 -> returnsCoordinatorPage();
            case R4_2 -> excludesCallerFromCoordinators();
            case R4_3 -> exposesOnlyCoordinatorSummaryFields();
            case R4_4 -> ordersCoordinatorsByDisplayName();
            case R4_5 -> appliesCoordinatorPaginationDefaults();
            case R4_6 -> reportsCoordinatorPaginationTotals();
            case R4_7 -> returnsEmptyCoordinatorItemsBeyondLastPage();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> speakerRequirements() {
        return Stream.of(arguments(R3_1), arguments(R3_2), arguments(R3_3), arguments(R3_4), arguments(R3_5),
                arguments(R3_6), arguments(R3_7));
    }

    static Stream<Arguments> coordinatorRequirements() {
        return Stream.of(arguments(R4_1), arguments(R4_2), arguments(R4_3), arguments(R4_4), arguments(R4_5),
                arguments(R4_6), arguments(R4_7));
    }

    void returnsSpeakerPage() {
        returnsRequestedPage(SPEAKERS, Role.SPEAKER, Role.COORDINATOR);
    }

    void returnsCoordinatorPage() {
        returnsRequestedPage(COORDINATORS, Role.COORDINATOR, Role.SPEAKER);
    }

    void returnsRequestedPage(String endpoint, Role listedRole, Role otherRole) {
        fixture.create("Zed", "zed@example.com", listedRole);
        fixture.create("Amy", "amy@example.com", listedRole);
        fixture.create("First", "first@example.com", otherRole);

        var response = getJson(endpoint, Map.of("page", "1", "size", "1"), null);

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("page").asInt()).isEqualTo(1);
        assertThat(body.get("size").asInt()).isEqualTo(1);
        assertThat(body.get("totalItems").asLong()).isEqualTo(2);
        assertThat(body.get("totalPages").asLong()).isEqualTo(2);
        assertThat(itemNames(body)).containsExactly("Amy");
    }

    void excludesCallerFromSpeakers() {
        excludesCaller(SPEAKERS, Role.SPEAKER);
    }

    void excludesCallerFromCoordinators() {
        excludesCaller(COORDINATORS, Role.COORDINATOR);
    }

    void excludesCaller(String endpoint, Role role) {
        fixture.create("A Caller", "caller@example.com", role);
        fixture.create("B Other", "other@example.com", role);
        fixture.create("C Other", "third@example.com", role);
        var token = tokenFor("caller@example.com", role);
        var firstItemPage = Map.of("page", "1", "size", "1");

        var authenticatedResponse = getJson(endpoint, firstItemPage, token);

        assertThat(authenticatedResponse.statusCode()).isEqualTo(200);
        var authenticatedBody = jsonTree(authenticatedResponse);
        assertThat(authenticatedBody.get("totalItems").asLong()).isEqualTo(2);
        assertThat(authenticatedBody.get("totalPages").asLong()).isEqualTo(2);
        assertThat(itemNames(authenticatedBody)).containsExactly("B Other");

        var anonymousResponse = getJson(endpoint, firstItemPage, null);

        assertThat(anonymousResponse.statusCode()).isEqualTo(200);
        var anonymousBody = jsonTree(anonymousResponse);
        assertThat(anonymousBody.get("totalItems").asLong()).isEqualTo(3);
        assertThat(anonymousBody.get("totalPages").asLong()).isEqualTo(3);
        assertThat(itemNames(anonymousBody)).containsExactly("A Caller");
    }

    void exposesOnlySpeakerSummaryFields() {
        exposesOnlySummaryFields(SPEAKERS, Role.SPEAKER);
    }

    void exposesOnlyCoordinatorSummaryFields() {
        exposesOnlySummaryFields(COORDINATORS, Role.COORDINATOR);
    }

    void exposesOnlySummaryFields(String endpoint, Role role) {
        fixture.create("Visible User", "visible@example.com", "A bio", role);

        var response = getJson(endpoint, Map.of(), null);

        assertThat(response.statusCode()).isEqualTo(200);
        var item = jsonTree(response).get("items").get(0);
        assertThat(item.size()).isEqualTo(2);
        assertThat(item.get("id").asText()).isNotBlank();
        assertThat(item.get("name").asText()).isEqualTo("Visible User");
        assertThat(item.has("email")).isFalse();
        assertThat(item.has("roles")).isFalse();
        assertThat(item.has("bio")).isFalse();
    }

    void ordersSpeakersByDisplayName() {
        ordersByDisplayName(SPEAKERS, Role.SPEAKER);
    }

    void ordersCoordinatorsByDisplayName() {
        ordersByDisplayName(COORDINATORS, Role.COORDINATOR);
    }

    void ordersByDisplayName(String endpoint, Role role) {
        fixture.create("Charlie", "charlie@example.com", role);
        fixture.create("Alice", "alice@example.com", role);
        fixture.create("Bob", "bob@example.com", role);

        var response = getJson(endpoint, Map.of(), null);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(itemNames(jsonTree(response))).containsExactly("Alice", "Bob", "Charlie");
    }

    void appliesSpeakerPaginationDefaults() {
        appliesPaginationDefaults(SPEAKERS);
    }

    void appliesCoordinatorPaginationDefaults() {
        appliesPaginationDefaults(COORDINATORS);
    }

    void appliesPaginationDefaults(String endpoint) {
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

            var response = getJson(endpoint, query, null);

            assertThat(response.statusCode()).isEqualTo(200);
            var body = jsonTree(response);
            assertThat(body.get("page").asInt()).isEqualTo(queryInput.expectedPage());
            assertThat(body.get("size").asInt()).isEqualTo(queryInput.expectedSize());
        }
    }

    void reportsSpeakerPaginationTotals() {
        reportsPaginationTotals(SPEAKERS, Role.SPEAKER);
    }

    void reportsCoordinatorPaginationTotals() {
        reportsPaginationTotals(COORDINATORS, Role.COORDINATOR);
    }

    void reportsPaginationTotals(String endpoint, Role role) {
        createMany(role, 11);

        var response = getJson(endpoint, Map.of("size", "5"), null);

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("items").size()).isEqualTo(5);
        assertThat(body.get("totalItems").asLong()).isEqualTo(11);
        assertThat(body.get("totalPages").asLong()).isEqualTo(3);

        var callerToken = tokenFor("user00@example.com", role);
        var authenticatedResponse = getJson(endpoint, Map.of("size", "5"), callerToken);

        assertThat(authenticatedResponse.statusCode()).isEqualTo(200);
        var authenticatedBody = jsonTree(authenticatedResponse);
        assertThat(authenticatedBody.get("totalItems").asLong()).isEqualTo(10);
        assertThat(authenticatedBody.get("totalPages").asLong()).isEqualTo(2);

        fixture.reset();
        var emptyResponse = getJson(endpoint, Map.of(), null);

        assertThat(emptyResponse.statusCode()).isEqualTo(200);
        var emptyBody = jsonTree(emptyResponse);
        assertThat(emptyBody.get("items").size()).isZero();
        assertThat(emptyBody.get("totalItems").asLong()).isZero();
        assertThat(emptyBody.get("totalPages").asLong()).isZero();
    }

    void returnsEmptySpeakerItemsBeyondLastPage() {
        returnsEmptyItemsBeyondLastPage(SPEAKERS, Role.SPEAKER);
    }

    void returnsEmptyCoordinatorItemsBeyondLastPage() {
        returnsEmptyItemsBeyondLastPage(COORDINATORS, Role.COORDINATOR);
    }

    void returnsEmptyItemsBeyondLastPage(String endpoint, Role role) {
        fixture.create("One", "one@example.com", role);
        fixture.create("Two", "two@example.com", role);

        var response = getJson(endpoint, Map.of("page", "3", "size", "2"), null);

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("items").size()).isZero();
        assertThat(body.get("page").asInt()).isEqualTo(3);
        assertThat(body.get("size").asInt()).isEqualTo(2);
        assertThat(body.get("totalItems").asLong()).isEqualTo(2);
        assertThat(body.get("totalPages").asLong()).isEqualTo(1);
    }

    void createMany(Role role, int count) {
        for (var index = 0; index < count; index++) {
            fixture.create("User %02d".formatted(index), "user%02d@example.com".formatted(index), role);
        }
    }

    static List<String> itemNames(JsonNode body) {
        return body.get("items").findValuesAsText("name");
    }
}
