package com.dearrudam.draft.boundary;

import static com.dearrudam.draft.DraftRequirement.Rn.R2_1;
import static com.dearrudam.draft.DraftRequirement.Rn.R2_2;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.draft.DraftRequirement.Rn;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class CreateDraftResourceTest {

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void createDraft(Rn requirement) {
        switch (requirement) {
            case R2_1 -> createsDraftOwnedByCaller();
            case R2_2 -> rejectsInvalidInputIdentifyingTheField();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R2_1, R2_2);
    }

    void createsDraftOwnedByCaller() {
        var ownerId = DraftApi.registerSpeakerSucceeding("Alice", "alice@example.com", DraftApi.PASSWORD, null);
        var token = DraftApi.loginSucceeding("alice@example.com", DraftApi.PASSWORD);

        var response = DraftApi.createDraft(
                DraftApi.draftBody("Modern Java", "A practical introduction to modern Java.", "INTERMEDIATE", 45), token);

        assertThat(response.statusCode()).isEqualTo(201);
        var json = response.jsonPath();
        var id = json.getLong("id");
        assertThat(id).isPositive();
        assertThat(json.getString("title")).isEqualTo("Modern Java");
        assertThat(DraftApi.abstractText(response)).isEqualTo("A practical introduction to modern Java.");
        assertThat(json.getString("level")).isEqualTo("INTERMEDIATE");
        assertThat(json.getInt("durationMinutes")).isEqualTo(45);
        assertThat(json.getLong("ownerId")).isEqualTo(ownerId);
        assertThat(json.getString("ownerName")).isEqualTo("Alice");
        assertThat(json.getString("createdAt")).isNotBlank();
        assertThat(json.getString("updatedAt")).isNotBlank();
        assertThat(response.body().asString()).doesNotContain("abstractText");

        var persisted = DraftApi.getDraft(id, token);
        assertThat(persisted.statusCode()).isEqualTo(200);
        assertThat(persisted.jsonPath().getString("title")).isEqualTo("Modern Java");
    }

    void rejectsInvalidInputIdentifyingTheField() {
        var token = DraftApi.speakerToken("Alice", "alice@example.com");

        assertInvalidCreate(DraftApi.draftBody(null, "Valid abstract", "BEGINNER", 30), "title", token);
        assertInvalidCreate(DraftApi.draftBody(" ", "Valid abstract", "BEGINNER", 30), "title", token);
        assertInvalidCreate(DraftApi.draftBody("Valid title", null, "BEGINNER", 30), "abstract", token);
        assertInvalidCreate(DraftApi.draftBody("Valid title", " ", "BEGINNER", 30), "abstract", token);
        assertInvalidCreate(DraftApi.draftBody("Valid title", "Valid abstract", null, 30), "level", token);
        assertInvalidCreate(DraftApi.draftBody("Valid title", "Valid abstract", "EXPERT", 30), "level", token);
        assertInvalidCreate(DraftApi.draftBody("Valid title", "Valid abstract", " ", 30), "level", token);
        assertInvalidCreate(DraftApi.draftBody("Valid title", "Valid abstract", "BEGINNER", null), "durationMinutes", token);
        assertInvalidCreate(DraftApi.draftBody("Valid title", "Valid abstract", "BEGINNER", 0), "durationMinutes", token);

        assertThat(DraftApi.listDrafts(token).jsonPath().getList("$")).isEmpty();
    }

    void assertInvalidCreate(Map<String, ?> body, String field, String token) {
        var response = DraftApi.createDraft(body, token);

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("field")).isEqualTo(field);
        assertThat(response.jsonPath().getString("error")).isNotBlank();
    }
}
