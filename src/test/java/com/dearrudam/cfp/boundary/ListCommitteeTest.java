package com.dearrudam.cfp.boundary;

import static com.dearrudam.cfp.CfpRequirement.Rn.R5_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R5_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R5_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R5_4;
import static com.dearrudam.cfp.boundary.CfpApi.committeePath;
import static com.dearrudam.cfp.boundary.CfpApi.get;
import static com.dearrudam.cfp.boundary.CfpApi.jsonTree;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.cfp.CfpRequirement.Rn;
import com.dearrudam.user.entity.Role;
import com.fasterxml.jackson.databind.JsonNode;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class ListCommitteeTest {

    @Inject
    CfpTestFixture fixture;

    @BeforeEach
    void reset() {
        fixture.reset();
    }

    @AfterEach
    void cleanUp() {
        fixture.reset();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void listCommittee(Rn requirement) {
        switch (requirement) {
            case R5_1 -> returnsCommitteeMembers();
            case R5_2 -> servesCommitteeReadWithoutAuthentication();
            case R5_3 -> ordersByMemberName();
            case R5_4 -> respondsNotFoundForMissingEventOrCfp();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R5_1), arguments(R5_2), arguments(R5_3), arguments(R5_4));
    }

    void returnsCommitteeMembers() {
        var owner = fixture.createUser("Listing Owner", "listing-owner@example.com", Role.COORDINATOR);
        var first = fixture.createUser("First Member", "first-member@example.com", Role.SPEAKER);
        var second = fixture.createUser("Second Member", "second-member@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);
        var firstMembership = fixture.addMember(cfp, first);
        var secondMembership = fixture.addMember(cfp, second);

        var response = get(committeePath(event.id));

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body).hasSize(2);
        assertMember(body.get(0), firstMembership.id.toString(), first.id.toString(), "First Member");
        assertMember(body.get(1), secondMembership.id.toString(), second.id.toString(), "Second Member");
    }

    void servesCommitteeReadWithoutAuthentication() {
        var owner = fixture.createUser("Public Committee Owner", "public-committee-owner@example.com", Role.COORDINATOR);
        var member = fixture.createUser("Public Committee Member", "public-committee-member@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);
        fixture.addMember(cfp, member);

        var response = get(committeePath(event.id));

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(jsonTree(response)).hasSize(1);
    }

    void ordersByMemberName() {
        var owner = fixture.createUser("Ordering Owner", "ordering-owner@example.com", Role.COORDINATOR);
        var zoe = fixture.createUser("Zoe Member", "zoe-member@example.com", Role.SPEAKER);
        var alice = fixture.createUser("Alice Member", "alice-member@example.com", Role.SPEAKER);
        var maria = fixture.createUser("Maria Member", "maria-member@example.com", Role.SPEAKER);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);
        fixture.addMember(cfp, zoe);
        fixture.addMember(cfp, alice);
        fixture.addMember(cfp, maria);

        var response = get(committeePath(event.id));

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(jsonTree(response).findValuesAsText("name")).containsExactly("Alice Member", "Maria Member", "Zoe Member");
    }

    void respondsNotFoundForMissingEventOrCfp() {
        var missingEvent = get(committeePath(UUID.randomUUID()));

        assertThat(missingEvent.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingEvent).get("error").asText()).isEqualTo("event not found");

        var owner = fixture.createUser("Missing Committee Owner", "missing-committee-owner@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);

        var missingCfp = get(committeePath(event.id));

        assertThat(missingCfp.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingCfp).get("error").asText()).isEqualTo("cfp not found");
    }

    void assertMember(JsonNode item, String id, String userId, String name) {
        assertThat(item.size()).isEqualTo(3);
        assertThat(item.get("id").asText()).isEqualTo(id);
        assertThat(item.get("userId").asText()).isEqualTo(userId);
        assertThat(item.get("name").asText()).isEqualTo(name);
    }
}
