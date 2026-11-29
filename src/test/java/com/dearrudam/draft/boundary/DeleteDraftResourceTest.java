package com.dearrudam.draft.boundary;

import static com.dearrudam.draft.DraftRequirement.Rn.R5_1;
import static com.dearrudam.draft.DraftRequirement.Rn.R5_2;
import static com.dearrudam.draft.DraftRequirement.Rn.R5_3;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.draft.DraftRequirement.Rn;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class DeleteDraftResourceTest {

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void deleteDraft(Rn requirement) {
        switch (requirement) {
            case R5_1 -> deletesOwnedDraft();
            case R5_2 -> rejectsMissingDraft();
            case R5_3 -> rejectsDraftOwnedByAnotherUser();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R5_1, R5_2, R5_3);
    }

    void deletesOwnedDraft() {
        var token = DraftApi.speakerToken("Alice", "alice@example.com");
        var draftId = DraftApi.createDraftSucceeding(token, DraftApi.validDraftBody());

        var response = DraftApi.deleteDraft(draftId, token);

        assertThat(response.statusCode()).isEqualTo(204);
        assertThat(response.body().asString()).isEmpty();
        assertThat(DraftApi.getDraft(draftId, token).statusCode()).isEqualTo(404);
        assertThat(DraftApi.listDrafts(token).jsonPath().getList("$")).isEmpty();
    }

    void rejectsMissingDraft() {
        var token = DraftApi.speakerToken("Alice", "alice@example.com");

        var response = DraftApi.deleteDraft(999, token);

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.jsonPath().getString("error")).isEqualTo("draft not found");
    }

    void rejectsDraftOwnedByAnotherUser() {
        var ownerToken = DraftApi.speakerToken("Alice", "alice@example.com");
        var otherToken = DraftApi.speakerToken("Bob", "bob@example.com");
        var draftId = DraftApi.createDraftSucceeding(ownerToken, DraftApi.validDraftBody());

        var response = DraftApi.deleteDraft(draftId, otherToken);

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.jsonPath().getString("error")).isEqualTo("forbidden");
        assertThat(DraftApi.getDraft(draftId, ownerToken).statusCode()).isEqualTo(200);
    }
}
