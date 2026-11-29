package com.dearrudam.draft.boundary;

import static com.dearrudam.draft.DraftRequirement.Rn.R4_1;
import static com.dearrudam.draft.DraftRequirement.Rn.R4_2;
import static com.dearrudam.draft.DraftRequirement.Rn.R4_3;
import static com.dearrudam.draft.DraftRequirement.Rn.R4_4;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.draft.DraftRequirement.Rn;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import jakarta.inject.Inject;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class UpdateDraftResourceTest {

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void updateDraft(Rn requirement) {
        switch (requirement) {
            case R4_1 -> appliesOnlyProvidedFields();
            case R4_2 -> rejectsMissingDraft();
            case R4_3 -> rejectsDraftOwnedByAnotherUser();
            case R4_4 -> rejectsInvalidFieldValuesIdentifyingTheField();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R4_1, R4_2, R4_3, R4_4);
    }

    void appliesOnlyProvidedFields() {
        var token = DraftApi.speakerToken("Alice", "alice@example.com");
        var draftId = DraftApi.createDraftSucceeding(token,
                DraftApi.draftBody("Original title", "Original abstract", "BEGINNER", 30));
        var createdAt = DraftApi.getDraft(draftId, token).jsonPath().getString("createdAt");

        var empty = DraftApi.updateDraft(draftId, DraftApi.draftBody(null, null, null, null), token);
        assertDraft(empty, "Original title", "Original abstract", "BEGINNER", 30);

        var titleOnly = DraftApi.updateDraft(draftId, DraftApi.draftBody("Updated title", null, null, null), token);
        assertDraft(titleOnly, "Updated title", "Original abstract", "BEGINNER", 30);

        var abstractOnly = DraftApi.updateDraft(draftId, DraftApi.draftBody(null, "Updated abstract", null, null), token);
        assertDraft(abstractOnly, "Updated title", "Updated abstract", "BEGINNER", 30);

        var levelOnly = DraftApi.updateDraft(draftId, DraftApi.draftBody(null, null, "ADVANCED", null), token);
        assertDraft(levelOnly, "Updated title", "Updated abstract", "ADVANCED", 30);

        var durationOnly = DraftApi.updateDraft(draftId, DraftApi.draftBody(null, null, null, 60), token);
        assertDraft(durationOnly, "Updated title", "Updated abstract", "ADVANCED", 60);
        assertThat(durationOnly.jsonPath().getString("createdAt")).isEqualTo(createdAt);
        assertThat(durationOnly.jsonPath().getString("updatedAt")).isNotBlank();
    }

    void rejectsMissingDraft() {
        var token = DraftApi.speakerToken("Alice", "alice@example.com");

        var response = DraftApi.updateDraft(999, DraftApi.draftBody("Updated", null, null, null), token);

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("error")).isEqualTo("draft not found");
    }

    void rejectsDraftOwnedByAnotherUser() {
        var ownerToken = DraftApi.speakerToken("Alice", "alice@example.com");
        var otherToken = DraftApi.speakerToken("Bob", "bob@example.com");
        var draftId = DraftApi.createDraftSucceeding(ownerToken,
                DraftApi.draftBody("Original title", "Original abstract", "BEGINNER", 30));

        var response = DraftApi.updateDraft(draftId, DraftApi.draftBody("Changed", null, null, null), otherToken);

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.jsonPath().getString("error")).isEqualTo("forbidden");
        assertDraft(DraftApi.getDraft(draftId, ownerToken), "Original title", "Original abstract", "BEGINNER", 30);
    }

    void rejectsInvalidFieldValuesIdentifyingTheField() {
        var token = DraftApi.speakerToken("Alice", "alice@example.com");
        var draftId = DraftApi.createDraftSucceeding(token,
                DraftApi.draftBody("Original title", "Original abstract", "BEGINNER", 30));

        assertInvalidUpdate(draftId, DraftApi.draftBody(" ", null, null, null), "title", token);
        assertInvalidUpdate(draftId, DraftApi.draftBody(null, " ", null, null), "abstract", token);
        assertInvalidUpdate(draftId, DraftApi.draftBody(null, null, "EXPERT", null), "level", token);
        assertInvalidUpdate(draftId, DraftApi.draftBody(null, null, " ", null), "level", token);
        assertInvalidUpdate(draftId, DraftApi.draftBody(null, null, null, 0), "durationMinutes", token);

        assertDraft(DraftApi.getDraft(draftId, token), "Original title", "Original abstract", "BEGINNER", 30);
    }

    void assertInvalidUpdate(long draftId, Map<String, ?> body, String field, String token) {
        var response = DraftApi.updateDraft(draftId, body, token);

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("field")).isEqualTo(field);
        assertThat(response.jsonPath().getString("error")).isNotBlank();
    }

    void assertDraft(Response response, String title, String abstractText, String level, int durationMinutes) {
        assertThat(response.statusCode()).isEqualTo(200);
        var json = response.jsonPath();
        assertThat(json.getString("title")).isEqualTo(title);
        assertThat(DraftApi.abstractText(response)).isEqualTo(abstractText);
        assertThat(json.getString("level")).isEqualTo(level);
        assertThat(json.getInt("durationMinutes")).isEqualTo(durationMinutes);
    }
}
