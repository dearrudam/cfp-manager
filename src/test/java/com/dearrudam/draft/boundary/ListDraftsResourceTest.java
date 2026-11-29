package com.dearrudam.draft.boundary;

import static com.dearrudam.draft.DraftRequirement.Rn.R1_1;
import static com.dearrudam.draft.DraftRequirement.Rn.R1_2;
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
class ListDraftsResourceTest {

    @Inject
    DatabaseCleaner database;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void listDrafts(Rn requirement) {
        switch (requirement) {
            case R1_1 -> returnsOnlyCallersDrafts();
            case R1_2 -> ordersMostRecentlyCreatedFirst();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R1_1, R1_2);
    }

    void returnsOnlyCallersDrafts() {
        var aliceToken = DraftApi.speakerToken("Alice", "alice@example.com");
        var bobToken = DraftApi.speakerToken("Bob", "bob@example.com");
        var aliceDraftId = DraftApi.createDraftSucceeding(aliceToken,
                DraftApi.draftBody("Alice talk", "Alice abstract", "BEGINNER", 30));
        DraftApi.createDraftSucceeding(bobToken,
                DraftApi.draftBody("Bob talk", "Bob abstract", "ADVANCED", 60));

        var response = DraftApi.listDrafts(aliceToken);

        assertThat(response.statusCode()).isEqualTo(200);
        var json = response.jsonPath();
        assertThat(json.getList("id", Long.class)).containsExactly(aliceDraftId);
        var drafts = json.getList("$", Map.class);
        assertThat(drafts.get(0).get("title")).isEqualTo("Alice talk");
        assertThat(drafts.get(0).get("abstract")).isEqualTo("Alice abstract");
        assertThat(drafts.get(0).get("ownerName")).isEqualTo("Alice");
        assertThat(response.body().asString()).doesNotContain("Bob talk");
    }

    void ordersMostRecentlyCreatedFirst() {
        var token = DraftApi.speakerToken("Alice", "alice@example.com");
        var firstId = DraftApi.createDraftSucceeding(token,
                DraftApi.draftBody("First", "First abstract", "BEGINNER", 30));
        var secondId = DraftApi.createDraftSucceeding(token,
                DraftApi.draftBody("Second", "Second abstract", "INTERMEDIATE", 45));

        var response = DraftApi.listDrafts(token);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getList("id", Long.class)).containsExactly(secondId, firstId);
    }
}
