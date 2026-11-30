package com.dearrudam.draft.boundary;

import static com.dearrudam.draft.DraftRequirement.Rn.R1_1;
import static com.dearrudam.draft.DraftRequirement.Rn.R1_2;
import static com.dearrudam.draft.DraftRequirement.Rn.R1_3;
import static com.dearrudam.draft.DraftRequirement.Rn.R1_4;
import static com.dearrudam.draft.DraftRequirement.Rn.R1_5;
import static com.dearrudam.draft.DraftRequirement.Rn.R2_1;
import static com.dearrudam.draft.DraftRequirement.Rn.R2_2;
import static com.dearrudam.draft.DraftRequirement.Rn.R3_1;
import static com.dearrudam.draft.DraftRequirement.Rn.R3_2;
import static com.dearrudam.draft.DraftRequirement.Rn.R3_3;
import static com.dearrudam.draft.DraftRequirement.Rn.R4_1;
import static com.dearrudam.draft.DraftRequirement.Rn.R4_2;
import static com.dearrudam.draft.DraftRequirement.Rn.R4_3;
import static com.dearrudam.draft.DraftRequirement.Rn.R4_4;
import static com.dearrudam.draft.DraftRequirement.Rn.R4_5;
import static com.dearrudam.draft.DraftRequirement.Rn.R5_1;
import static com.dearrudam.draft.DraftRequirement.Rn.R5_2;
import static com.dearrudam.draft.DraftRequirement.Rn.R5_3;
import static com.dearrudam.draft.DraftRequirement.Rn.R6_1;
import static com.dearrudam.draft.boundary.DraftApi.deleteJson;
import static com.dearrudam.draft.boundary.DraftApi.draftJson;
import static com.dearrudam.draft.boundary.DraftApi.getJson;
import static com.dearrudam.draft.boundary.DraftApi.json;
import static com.dearrudam.draft.boundary.DraftApi.jsonTree;
import static com.dearrudam.draft.boundary.DraftApi.postJson;
import static com.dearrudam.draft.boundary.DraftApi.putJson;
import static com.dearrudam.draft.boundary.DraftApi.tokenFor;
import static com.dearrudam.draft.boundary.DraftApi.updateJson;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.draft.DraftRequirement.Rn;
import com.dearrudam.draft.entity.Draft;
import com.dearrudam.user.entity.Role;
import com.fasterxml.jackson.databind.JsonNode;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class DraftsTest {

    static final String DRAFTS = "/api/v1/drafts";

    @Inject
    DraftTestFixture fixture;

    @BeforeEach
    void reset() {
        fixture.reset();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("listRequirements")
    void listDrafts(Rn requirement) {
        switch (requirement) {
            case R1_1 -> returnsOnlyCallerDrafts();
            case R1_2 -> ordersMostRecentlyCreatedFirstBeforePaginating();
            case R1_3 -> appliesPaginationDefaults();
            case R1_4 -> reportsCallerPaginationTotals();
            case R1_5 -> returnsEmptyItemsBeyondLastPage();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("createRequirements")
    void createDraft(Rn requirement) {
        switch (requirement) {
            case R2_1 -> createsOwnedDraft();
            case R2_2 -> rejectsInvalidCreateInput();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("getRequirements")
    void getDraft(Rn requirement) {
        switch (requirement) {
            case R3_1 -> returnsOwnedDraft();
            case R3_2 -> rejectsMissingDraftRead();
            case R3_3 -> rejectsForeignDraftRead();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("updateRequirements")
    void updateDraft(Rn requirement) {
        switch (requirement) {
            case R4_1 -> appliesOnlyProvidedUpdateFields();
            case R4_2 -> rejectsMissingDraftUpdate();
            case R4_3 -> rejectsForeignDraftUpdate();
            case R4_4 -> rejectsInvalidUpdateFields();
            case R4_5 -> rejectsUpdateWithoutMutableField();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("deleteRequirements")
    void deleteDraft(Rn requirement) {
        switch (requirement) {
            case R5_1 -> deletesOwnedDraft();
            case R5_2 -> rejectsMissingDraftDelete();
            case R5_3 -> rejectsForeignDraftDelete();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("speakerAccessRequirements")
    void speakerAccess(Rn requirement) {
        switch (requirement) {
            case R6_1 -> restrictsEveryOperationToAuthenticatedSpeakers();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> listRequirements() {
        return Stream.of(arguments(R1_1), arguments(R1_2), arguments(R1_3), arguments(R1_4), arguments(R1_5));
    }

    static Stream<Arguments> createRequirements() {
        return Stream.of(arguments(R2_1), arguments(R2_2));
    }

    static Stream<Arguments> getRequirements() {
        return Stream.of(arguments(R3_1), arguments(R3_2), arguments(R3_3));
    }

    static Stream<Arguments> updateRequirements() {
        return Stream.of(arguments(R4_1), arguments(R4_2), arguments(R4_3), arguments(R4_4), arguments(R4_5));
    }

    static Stream<Arguments> deleteRequirements() {
        return Stream.of(arguments(R5_1), arguments(R5_2), arguments(R5_3));
    }

    static Stream<Arguments> speakerAccessRequirements() {
        return Stream.of(arguments(R6_1));
    }

    void returnsOnlyCallerDrafts() {
        var owner = fixture.createUser("Owner", "owner@example.com", Role.SPEAKER);
        var other = fixture.createUser("Other", "other@example.com", Role.SPEAKER);
        fixture.createDraft(owner, "Newer Owned Draft", Instant.parse("2026-01-01T11:00:00Z"));
        var owned = fixture.createDraft(owner, "Owned Draft", "Owned abstract", Draft.Level.INTERMEDIATE, 35,
                Instant.parse("2026-01-01T10:00:00Z"));
        fixture.createDraft(other, "Other Draft", Instant.parse("2026-01-01T12:00:00Z"));
        var token = tokenFor(owner.email, Role.SPEAKER);

        var response = getJson(DRAFTS, Map.of("page", "2", "size", "1"), token);

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("items")).hasSize(1);
        assertThat(body.get("page").asInt()).isEqualTo(2);
        assertThat(body.get("size").asInt()).isEqualTo(1);
        assertThat(body.get("totalItems").asLong()).isEqualTo(2);
        assertDraft(body.get("items").get(0), owned);
    }

    void ordersMostRecentlyCreatedFirstBeforePaginating() {
        var owner = fixture.createUser("Owner", "ordering@example.com", Role.SPEAKER);
        fixture.createDraft(owner, "Old", Instant.parse("2026-01-01T09:00:00Z"));
        fixture.createDraft(owner, "Newest", Instant.parse("2026-01-01T12:00:00Z"));
        fixture.createDraft(owner, "Middle", Instant.parse("2026-01-01T10:00:00Z"));
        var token = tokenFor(owner.email, Role.SPEAKER);

        var firstPage = getJson(DRAFTS, Map.of("page", "1", "size", "2"), token);
        var secondPage = getJson(DRAFTS, Map.of("page", "2", "size", "2"), token);

        assertThat(firstPage.statusCode()).isEqualTo(200);
        assertThat(itemTexts(jsonTree(firstPage), "title")).containsExactly("Newest", "Middle");
        assertThat(secondPage.statusCode()).isEqualTo(200);
        assertThat(itemTexts(jsonTree(secondPage), "title")).containsExactly("Old");
    }

    void appliesPaginationDefaults() {
        var owner = fixture.createUser("Owner", "pagination@example.com", Role.SPEAKER);
        var createdAt = Instant.parse("2026-01-01T10:00:00Z");
        for (var index = 1; index <= 11; index++) {
            fixture.createDraft(owner, "Draft " + index, createdAt.plusSeconds(index));
        }
        var token = tokenFor(owner.email, Role.SPEAKER);
        record QueryCase(Map<String, String> query, int expectedPage, int expectedSize) {
        }
        var cases = List.of(
                new QueryCase(Map.of(), 1, 10),
                new QueryCase(Map.of("page", "", "size", ""), 1, 10),
                new QueryCase(Map.of("page", "abc", "size", "abc"), 1, 10),
                new QueryCase(Map.of("page", "0", "size", "0"), 1, 10),
                new QueryCase(Map.of("page", "-2", "size", "-5"), 1, 10),
                new QueryCase(Map.of("page", "2", "size", "invalid"), 2, 10));

        for (var queryCase : cases) {
            var response = getJson(DRAFTS, queryCase.query(), token);

            assertThat(response.statusCode()).isEqualTo(200);
            var body = jsonTree(response);
            assertThat(body.get("page").asInt()).isEqualTo(queryCase.expectedPage());
            assertThat(body.get("size").asInt()).isEqualTo(queryCase.expectedSize());
        }
    }

    void reportsCallerPaginationTotals() {
        var owner = fixture.createUser("Owner", "totals@example.com", Role.SPEAKER);
        var other = fixture.createUser("Other", "other-totals@example.com", Role.SPEAKER);
        var emptyOwner = fixture.createUser("Empty", "empty-totals@example.com", Role.SPEAKER);
        var createdAt = Instant.parse("2026-01-01T10:00:00Z");
        for (var index = 1; index <= 3; index++) {
            fixture.createDraft(owner, "Owner Draft " + index, createdAt.plusSeconds(index));
        }
        for (var index = 1; index <= 5; index++) {
            fixture.createDraft(other, "Other Draft " + index, createdAt.plusSeconds(100 + index));
        }

        var response = getJson(DRAFTS, Map.of("page", "1", "size", "2"), tokenFor(owner.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("items")).hasSize(2);
        assertThat(body.get("page").asInt()).isEqualTo(1);
        assertThat(body.get("size").asInt()).isEqualTo(2);
        assertThat(body.get("totalItems").asLong()).isEqualTo(3);
        assertThat(body.get("totalPages").asLong()).isEqualTo(2);

        var emptyResponse = getJson(DRAFTS, Map.of(), tokenFor(emptyOwner.email, Role.SPEAKER));

        assertThat(emptyResponse.statusCode()).isEqualTo(200);
        var emptyBody = jsonTree(emptyResponse);
        assertThat(emptyBody.get("items")).isEmpty();
        assertThat(emptyBody.get("totalItems").asLong()).isZero();
        assertThat(emptyBody.get("totalPages").asLong()).isZero();
    }

    void returnsEmptyItemsBeyondLastPage() {
        var owner = fixture.createUser("Owner", "beyond@example.com", Role.SPEAKER);
        var createdAt = Instant.parse("2026-01-01T10:00:00Z");
        for (var index = 1; index <= 3; index++) {
            fixture.createDraft(owner, "Draft " + index, createdAt.plusSeconds(index));
        }

        var response = getJson(DRAFTS, Map.of("page", "4", "size", "2"), tokenFor(owner.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("items")).isEmpty();
        assertThat(body.get("page").asInt()).isEqualTo(4);
        assertThat(body.get("size").asInt()).isEqualTo(2);
        assertThat(body.get("totalItems").asLong()).isEqualTo(3);
        assertThat(body.get("totalPages").asLong()).isEqualTo(2);
    }

    void createsOwnedDraft() {
        var owner = fixture.createUser("Owner", "create@example.com", Role.SPEAKER);
        var token = tokenFor(owner.email, Role.SPEAKER);
        var levels = List.of(Draft.Level.BEGINNER, Draft.Level.INTERMEDIATE, Draft.Level.ADVANCED);

        for (var index = 0; index < levels.size(); index++) {
            var level = levels.get(index);
            var title = index == 0 ? "a".repeat(255) : level.name() + " Draft";
            var durationMinutes = index == 0 ? 1 : 45 + index;
            var response = postJson(DRAFTS, draftJson(title, level.name() + " abstract", level.name(), durationMinutes), token);

            assertThat(response.statusCode()).isEqualTo(201);
            var body = jsonTree(response);
            assertThat(body.size()).isEqualTo(5);
            assertThat(body.get("id").asText()).isNotBlank();
            assertThat(body.get("title").asText()).isEqualTo(title);
            assertThat(body.get("abstract").asText()).isEqualTo(level.name() + " abstract");
            assertThat(body.get("level").asText()).isEqualTo(level.name());
            assertThat(body.get("durationMinutes").asInt()).isEqualTo(durationMinutes);
            var persisted = fixture.findById(UUID.fromString(body.get("id").asText())).orElseThrow();
            assertThat(persisted.owner.id).isEqualTo(owner.id);
        }
        assertThat(fixture.count()).isEqualTo(3);
    }

    void rejectsInvalidCreateInput() {
        var owner = fixture.createUser("Owner", "invalid-create@example.com", Role.SPEAKER);
        var token = tokenFor(owner.email, Role.SPEAKER);
        record InvalidCreate(LinkedHashMap<String, Object> payload, String expectedField) {
        }
        var cases = List.of(
                new InvalidCreate(createPayloadWithout("title"), "title"),
                new InvalidCreate(createPayloadWith("title", null), "title"),
                new InvalidCreate(createPayloadWith("title", " "), "title"),
                new InvalidCreate(createPayloadWith("title", "a".repeat(256)), "title"),
                new InvalidCreate(createPayloadWithout("abstract"), "abstract"),
                new InvalidCreate(createPayloadWith("abstract", null), "abstract"),
                new InvalidCreate(createPayloadWith("abstract", " "), "abstract"),
                new InvalidCreate(createPayloadWithout("level"), "level"),
                new InvalidCreate(createPayloadWith("level", null), "level"),
                new InvalidCreate(createPayloadWith("level", " "), "level"),
                new InvalidCreate(createPayloadWith("level", "beginner"), "level"),
                new InvalidCreate(createPayloadWithout("durationMinutes"), "durationMinutes"),
                new InvalidCreate(createPayloadWith("durationMinutes", null), "durationMinutes"),
                new InvalidCreate(createPayloadWith("durationMinutes", 0), "durationMinutes"),
                new InvalidCreate(createPayloadWith("durationMinutes", -1), "durationMinutes"),
                new InvalidCreate(createPayloadWith("durationMinutes", "45"), "durationMinutes"),
                new InvalidCreate(createPayloadWith("durationMinutes", 1.5), "durationMinutes"),
                new InvalidCreate(createPayloadWith("durationMinutes", true), "durationMinutes"),
                new InvalidCreate(createPayloadWith("durationMinutes", Map.of("minutes", 45)), "durationMinutes"));

        for (var invalid : cases) {
            var response = postJson(DRAFTS, json(invalid.payload()), token);

            assertThat(response.statusCode()).isEqualTo(400);
            var body = jsonTree(response);
            assertThat(body.get("error").asText()).isNotBlank();
            assertThat(body.get("field").asText()).isEqualTo(invalid.expectedField());
        }
        assertThat(fixture.count()).isZero();
    }

    void returnsOwnedDraft() {
        var owner = fixture.createUser("Owner", "read@example.com", Role.SPEAKER);
        var draft = fixture.createDraft(owner, "Read Draft", "Read abstract", Draft.Level.ADVANCED, 60,
                Instant.parse("2026-01-01T10:00:00Z"));

        var response = getJson(DRAFTS + "/" + draft.id, Map.of(), tokenFor(owner.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(200);
        assertDraft(jsonTree(response), draft);
    }

    void rejectsMissingDraftRead() {
        var owner = fixture.createUser("Owner", "missing-read@example.com", Role.SPEAKER);

        var response = getJson(DRAFTS + "/" + UUID.randomUUID(), Map.of(), tokenFor(owner.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(jsonTree(response).get("error").asText()).isNotBlank();
    }

    void rejectsForeignDraftRead() {
        var owner = fixture.createUser("Owner", "foreign-owner@example.com", Role.SPEAKER);
        var caller = fixture.createUser("Caller", "foreign-caller@example.com", Role.SPEAKER);
        var draft = fixture.createDraft(owner, "Foreign Draft", Instant.parse("2026-01-01T10:00:00Z"));

        var response = getJson(DRAFTS + "/" + draft.id, Map.of(), tokenFor(caller.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(jsonTree(response).get("error").asText()).isNotBlank();
    }

    void appliesOnlyProvidedUpdateFields() {
        var owner = fixture.createUser("Owner", "update@example.com", Role.SPEAKER);
        var draft = fixture.createDraft(owner, "Original Title", "Original abstract", Draft.Level.BEGINNER, 30,
                Instant.parse("2026-01-01T10:00:00Z"));
        var token = tokenFor(owner.email, Role.SPEAKER);
        var path = DRAFTS + "/" + draft.id;

        var titleResponse = putJson(path, updateJson("title", "Updated Title"), token);

        assertDraftUpdate(titleResponse, draft.id, "Updated Title", "Original abstract", "BEGINNER", 30);

        var abstractResponse = putJson(path, updateJson("abstract", "Updated abstract"), token);

        assertDraftUpdate(abstractResponse, draft.id, "Updated Title", "Updated abstract", "BEGINNER", 30);

        var levelResponse = putJson(path, updateJson("level", "ADVANCED"), token);

        assertDraftUpdate(levelResponse, draft.id, "Updated Title", "Updated abstract", "ADVANCED", 30);

        var durationResponse = putJson(path, draftJson(null, null, null, 90), token);

        assertDraftUpdate(durationResponse, draft.id, "Updated Title", "Updated abstract", "ADVANCED", 90);
        var persisted = fixture.findById(draft.id).orElseThrow();
        assertThat(persisted.title).isEqualTo("Updated Title");
        assertThat(persisted.abstractText).isEqualTo("Updated abstract");
        assertThat(persisted.level).isEqualTo(Draft.Level.ADVANCED);
        assertThat(persisted.durationMinutes).isEqualTo(90);
    }

    void rejectsMissingDraftUpdate() {
        var owner = fixture.createUser("Owner", "missing-update@example.com", Role.SPEAKER);

        var response = putJson(DRAFTS + "/" + UUID.randomUUID(), updateJson("title", "Updated"),
                tokenFor(owner.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(jsonTree(response).get("error").asText()).isNotBlank();
    }

    void rejectsForeignDraftUpdate() {
        var owner = fixture.createUser("Owner", "update-owner@example.com", Role.SPEAKER);
        var caller = fixture.createUser("Caller", "update-caller@example.com", Role.SPEAKER);
        var draft = fixture.createDraft(owner, "Original Title", "Original abstract", Draft.Level.BEGINNER, 30,
                Instant.parse("2026-01-01T10:00:00Z"));

        var response = putJson(DRAFTS + "/" + draft.id, updateJson("title", "Updated Title"),
                tokenFor(caller.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        var persisted = fixture.findById(draft.id).orElseThrow();
        assertThat(persisted.title).isEqualTo("Original Title");
    }

    void rejectsInvalidUpdateFields() {
        var owner = fixture.createUser("Owner", "invalid-update@example.com", Role.SPEAKER);
        var draft = fixture.createDraft(owner, "Original Title", "Original abstract", Draft.Level.BEGINNER, 30,
                Instant.parse("2026-01-01T10:00:00Z"));
        var token = tokenFor(owner.email, Role.SPEAKER);
        record InvalidUpdate(String field, Object value, String expectedField) {
        }
        var cases = List.of(
                new InvalidUpdate("title", " ", "title"),
                new InvalidUpdate("title", "a".repeat(256), "title"),
                new InvalidUpdate("abstract", " ", "abstract"),
                new InvalidUpdate("level", " ", "level"),
                new InvalidUpdate("level", "beginner", "level"),
                new InvalidUpdate("durationMinutes", 0, "durationMinutes"),
                new InvalidUpdate("durationMinutes", -1, "durationMinutes"),
                new InvalidUpdate("durationMinutes", "45", "durationMinutes"),
                new InvalidUpdate("durationMinutes", 1.5, "durationMinutes"),
                new InvalidUpdate("durationMinutes", true, "durationMinutes"),
                new InvalidUpdate("durationMinutes", Map.of("minutes", 45), "durationMinutes"));

        for (var invalid : cases) {
            var response = putJson(DRAFTS + "/" + draft.id, updateJson(invalid.field(), invalid.value()), token);

            assertThat(response.statusCode()).isEqualTo(400);
            var body = jsonTree(response);
            assertThat(body.get("error").asText()).isNotBlank();
            assertThat(body.get("field").asText()).isEqualTo(invalid.expectedField());
        }
        var persisted = fixture.findById(draft.id).orElseThrow();
        assertThat(persisted.title).isEqualTo("Original Title");
        assertThat(persisted.abstractText).isEqualTo("Original abstract");
        assertThat(persisted.level).isEqualTo(Draft.Level.BEGINNER);
        assertThat(persisted.durationMinutes).isEqualTo(30);
    }

    void rejectsUpdateWithoutMutableField() {
        var owner = fixture.createUser("Owner", "empty-update@example.com", Role.SPEAKER);
        var draft = fixture.createDraft(owner, "Original Title", "Original abstract", Draft.Level.BEGINNER, 30,
                Instant.parse("2026-01-01T10:00:00Z"));
        var token = tokenFor(owner.email, Role.SPEAKER);

        for (var payload : List.of("{}", draftJson(null, null, null, null), updateJson("title", null))) {
            var response = putJson(DRAFTS + "/" + draft.id, payload, token);

            assertThat(response.statusCode()).isEqualTo(400);
            var body = jsonTree(response);
            assertThat(body.get("error").asText()).isNotBlank();
            assertThat(body.get("field").asText()).isEqualTo("request");
        }
        var persisted = fixture.findById(draft.id).orElseThrow();
        assertThat(persisted.title).isEqualTo("Original Title");
    }

    void deletesOwnedDraft() {
        var owner = fixture.createUser("Owner", "delete@example.com", Role.SPEAKER);
        var draft = fixture.createDraft(owner, "Delete Draft", Instant.parse("2026-01-01T10:00:00Z"));

        var response = deleteJson(DRAFTS + "/" + draft.id, tokenFor(owner.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(204);
        assertThat(response.asString()).isEmpty();
        assertThat(fixture.count()).isZero();
    }

    void rejectsMissingDraftDelete() {
        var owner = fixture.createUser("Owner", "missing-delete@example.com", Role.SPEAKER);

        var response = deleteJson(DRAFTS + "/" + UUID.randomUUID(), tokenFor(owner.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(jsonTree(response).get("error").asText()).isNotBlank();
    }

    void rejectsForeignDraftDelete() {
        var owner = fixture.createUser("Owner", "delete-owner@example.com", Role.SPEAKER);
        var caller = fixture.createUser("Caller", "delete-caller@example.com", Role.SPEAKER);
        var draft = fixture.createDraft(owner, "Delete Draft", Instant.parse("2026-01-01T10:00:00Z"));

        var response = deleteJson(DRAFTS + "/" + draft.id, tokenFor(caller.email, Role.SPEAKER));

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        assertThat(fixture.count()).isEqualTo(1);
    }

    void restrictsEveryOperationToAuthenticatedSpeakers() {
        var owner = fixture.createUser("Owner", "secure-owner@example.com", Role.SPEAKER);
        fixture.createUser("Coordinator", "secure-coordinator@example.com", Role.COORDINATOR);
        var draft = fixture.createDraft(owner, "Secure Draft", Instant.parse("2026-01-01T10:00:00Z"));
        var coordinatorToken = tokenFor("secure-coordinator@example.com", Role.COORDINATOR);
        var createBody = draftJson("New Draft", "New abstract", "BEGINNER", 45);
        var updateBody = updateJson("title", "Updated Title");
        record Operation(String name, Supplier<Response> anonymous, Supplier<Response> coordinator) {
        }
        var operations = List.of(
                new Operation("list", () -> getJson(DRAFTS, Map.of(), null), () -> getJson(DRAFTS, Map.of(), coordinatorToken)),
                new Operation("create", () -> postJson(DRAFTS, createBody, null), () -> postJson(DRAFTS, createBody, coordinatorToken)),
                new Operation("get", () -> getJson(DRAFTS + "/" + draft.id, Map.of(), null),
                        () -> getJson(DRAFTS + "/" + draft.id, Map.of(), coordinatorToken)),
                new Operation("update", () -> putJson(DRAFTS + "/" + draft.id, updateBody, null),
                        () -> putJson(DRAFTS + "/" + draft.id, updateBody, coordinatorToken)),
                new Operation("delete", () -> deleteJson(DRAFTS + "/" + draft.id, null),
                        () -> deleteJson(DRAFTS + "/" + draft.id, coordinatorToken)));

        for (var operation : operations) {
            var anonymous = operation.anonymous().get();
            var coordinator = operation.coordinator().get();

            assertThat(anonymous.statusCode()).as(operation.name() + " anonymous").isEqualTo(401);
            assertThat(jsonTree(anonymous).get("error").asText()).isNotBlank();
            assertThat(coordinator.statusCode()).as(operation.name() + " coordinator").isEqualTo(403);
            assertThat(jsonTree(coordinator).get("error").asText()).isNotBlank();
        }
        assertThat(fixture.count()).isEqualTo(1);
    }

    LinkedHashMap<String, Object> validCreatePayload() {
        var payload = new LinkedHashMap<String, Object>();
        payload.put("title", "Valid Title");
        payload.put("abstract", "Valid abstract");
        payload.put("level", "BEGINNER");
        payload.put("durationMinutes", 45);
        return payload;
    }

    LinkedHashMap<String, Object> createPayloadWithout(String field) {
        var payload = validCreatePayload();
        payload.remove(field);
        return payload;
    }

    LinkedHashMap<String, Object> createPayloadWith(String field, Object value) {
        var payload = validCreatePayload();
        payload.put(field, value);
        return payload;
    }

    void assertDraft(JsonNode node, Draft draft) {
        assertThat(node.size()).isEqualTo(5);
        assertThat(node.get("id").asText()).isEqualTo(draft.id.toString());
        assertThat(node.get("title").asText()).isEqualTo(draft.title);
        assertThat(node.get("abstract").asText()).isEqualTo(draft.abstractText);
        assertThat(node.get("level").asText()).isEqualTo(draft.level.name());
        assertThat(node.get("durationMinutes").asInt()).isEqualTo(draft.durationMinutes);
    }

    void assertDraftUpdate(Response response, UUID id, String title, String abstractText, String level, int durationMinutes) {
        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.size()).isEqualTo(5);
        assertThat(body.get("id").asText()).isEqualTo(id.toString());
        assertThat(body.get("title").asText()).isEqualTo(title);
        assertThat(body.get("abstract").asText()).isEqualTo(abstractText);
        assertThat(body.get("level").asText()).isEqualTo(level);
        assertThat(body.get("durationMinutes").asInt()).isEqualTo(durationMinutes);
    }

    List<String> itemTexts(JsonNode body, String field) {
        return StreamSupport.stream(body.get("items").spliterator(), false)
                .map(item -> item.get(field).asText())
                .toList();
    }
}
