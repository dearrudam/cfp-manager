package com.dearrudam.draft.boundary;

import static com.dearrudam.draft.DraftRequirement.Rn.R3_1;
import static com.dearrudam.draft.DraftRequirement.Rn.R3_2;
import static com.dearrudam.draft.DraftRequirement.Rn.R3_3;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.draft.DraftRequirement.Rn;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class GetDraftResourceTest {

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void getDraft(Rn requirement) {
        switch (requirement) {
            case R3_1 -> returnsOwnedDraft();
            case R3_2 -> rejectsMissingDraft();
            case R3_3 -> rejectsDraftOwnedByAnotherUser();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R3_1, R3_2, R3_3);
    }

    void returnsOwnedDraft() {
        var ownerId = DraftApi.registerSpeakerSucceeding("Alice", "alice@example.com", DraftApi.PASSWORD, null);
        var token = DraftApi.loginSucceeding("alice@example.com", DraftApi.PASSWORD);
        var draftId = DraftApi.createDraftSucceeding(token,
                DraftApi.draftBody("Modern Java", "A practical introduction.", "ADVANCED", 50));

        var response = DraftApi.getDraft(draftId, token);

        assertThat(response.statusCode()).isEqualTo(200);
        var json = response.jsonPath();
        assertThat(json.getLong("id")).isEqualTo(draftId);
        assertThat(json.getString("title")).isEqualTo("Modern Java");
        assertThat(DraftApi.abstractText(response)).isEqualTo("A practical introduction.");
        assertThat(json.getString("level")).isEqualTo("ADVANCED");
        assertThat(json.getInt("durationMinutes")).isEqualTo(50);
        assertThat(json.getLong("ownerId")).isEqualTo(ownerId);
        assertThat(json.getString("ownerName")).isEqualTo("Alice");
        assertThat(json.getString("createdAt")).isNotBlank();
        assertThat(json.getString("updatedAt")).isNotBlank();
    }

    void rejectsMissingDraft() {
        var token = DraftApi.speakerToken("Alice", "alice@example.com");

        var response = DraftApi.getDraft(999, token);

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("error")).isEqualTo("draft not found");
    }

    void rejectsDraftOwnedByAnotherUser() {
        var ownerToken = DraftApi.speakerToken("Alice", "alice@example.com");
        var otherToken = DraftApi.speakerToken("Bob", "bob@example.com");
        var draftId = DraftApi.createDraftSucceeding(ownerToken, DraftApi.validDraftBody());

        var response = DraftApi.getDraft(draftId, otherToken);

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.jsonPath().getString("error")).isEqualTo("forbidden");
        assertThat(DraftApi.getDraft(draftId, ownerToken).statusCode()).isEqualTo(200);
    }
}
