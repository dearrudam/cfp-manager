package com.dearrudam.draft.boundary;

import static com.dearrudam.draft.DraftRequirement.Rn.R6_1;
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
class DraftSecurityResourceTest {

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void restrictDraftOperationsToAuthenticatedSpeakers(Rn requirement) {
        switch (requirement) {
            case R6_1 -> rejectsUnauthenticatedInvalidAndNonSpeakerCallers();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R6_1);
    }

    void rejectsUnauthenticatedInvalidAndNonSpeakerCallers() {
        var ownerToken = DraftApi.speakerToken("Alice", "alice@example.com");
        var coordinatorToken = DraftApi.coordinatorToken("Carol", "carol@example.com");
        var draftId = DraftApi.createDraftSucceeding(ownerToken, DraftApi.validDraftBody());
        var createBody = DraftApi.draftBody("Another talk", "Another abstract", "INTERMEDIATE", 40);
        var updateBody = DraftApi.draftBody("Changed by unauthorized caller", null, null, null);

        assertRejectedForAllEndpoints(null, 401, "unauthorized", draftId, createBody, updateBody);
        assertRejectedForAllEndpoints("invalid-token", 401, "unauthorized", draftId, createBody, updateBody);
        assertRejectedForAllEndpoints(coordinatorToken, 403, "forbidden", draftId, createBody, updateBody);

        var draft = DraftApi.getDraft(draftId, ownerToken);
        assertThat(draft.statusCode()).isEqualTo(200);
        assertThat(draft.jsonPath().getString("title")).isEqualTo("Modern Java");
    }

    void assertRejectedForAllEndpoints(String token, int status, String error, long draftId,
            Map<String, ?> createBody, Map<String, ?> updateBody) {
        assertRejected(DraftApi.listDrafts(token), status, error);
        assertRejected(DraftApi.createDraft(createBody, token), status, error);
        assertRejected(DraftApi.getDraft(draftId, token), status, error);
        assertRejected(DraftApi.updateDraft(draftId, updateBody, token), status, error);
        assertRejected(DraftApi.deleteDraft(draftId, token), status, error);
    }

    void assertRejected(Response response, int status, String error) {
        assertThat(response.statusCode()).isEqualTo(status);
        assertThat(response.jsonPath().getString("error")).isEqualTo(error);
    }
}
