package com.dearrudam.cfp.boundary;

import static com.dearrudam.cfp.CfpRequirement.Rn.R1_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R1_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R1_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R1_4;
import static com.dearrudam.cfp.boundary.CfpApi.cfpPath;
import static com.dearrudam.cfp.boundary.CfpApi.get;
import static com.dearrudam.cfp.boundary.CfpApi.jsonTree;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.cfp.CfpRequirement.Rn;
import com.dearrudam.cfp.entity.CfpStatus;
import com.dearrudam.user.entity.Role;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class GetCfpTest {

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
    void getCfp(Rn requirement) {
        switch (requirement) {
            case R1_1 -> returnsCfpRepresentation();
            case R1_2 -> respondsNotFoundForMissingEventOrCfp();
            case R1_3 -> servesCfpReadWithoutAuthentication();
            case R1_4 -> representsStatusExactly();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R1_1), arguments(R1_2), arguments(R1_3), arguments(R1_4));
    }

    void returnsCfpRepresentation() {
        var owner = fixture.createUser("CFP Owner", "get-owner@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);
        var openedAt = Instant.parse("2027-01-10T10:00:00Z");
        var closedAt = Instant.parse("2027-02-10T10:00:00Z");
        var cfp = fixture.createCfp(event, CfpStatus.CLOSED, openedAt, closedAt);

        var response = get(cfpPath(event.id));

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.size()).isEqualTo(5);
        assertThat(body.get("id").asText()).isEqualTo(cfp.id.toString());
        assertThat(body.get("eventId").asText()).isEqualTo(event.id.toString());
        assertThat(body.get("status").asText()).isEqualTo("CLOSED");
        assertThat(body.get("openedAt").asText()).isEqualTo(openedAt.toString());
        assertThat(body.get("closedAt").asText()).isEqualTo(closedAt.toString());
    }

    void respondsNotFoundForMissingEventOrCfp() {
        var missingEvent = get(cfpPath(UUID.randomUUID()));

        assertThat(missingEvent.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingEvent).get("error").asText()).isEqualTo("event not found");

        var owner = fixture.createUser("No CFP Owner", "no-cfp-owner@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);

        var missingCfp = get(cfpPath(event.id));

        assertThat(missingCfp.statusCode()).isEqualTo(404);
        assertThat(jsonTree(missingCfp).get("error").asText()).isEqualTo("cfp not found");
    }

    void servesCfpReadWithoutAuthentication() {
        var owner = fixture.createUser("Public CFP Owner", "public-cfp-owner@example.com", Role.COORDINATOR);
        var event = fixture.createEvent(owner);
        var cfp = fixture.createCfp(event);

        var response = get(cfpPath(event.id));

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(jsonTree(response).get("id").asText()).isEqualTo(cfp.id.toString());
    }

    void representsStatusExactly() {
        var owner = fixture.createUser("Status Owner", "status-owner@example.com", Role.COORDINATOR);
        var closedEvent = fixture.createEvent("Closed Event", owner);
        var openEvent = fixture.createEvent("Open Event", owner);
        fixture.createCfp(closedEvent, CfpStatus.CLOSED, null, null);
        fixture.createCfp(openEvent, CfpStatus.OPEN, Instant.parse("2027-01-10T10:00:00Z"), null);

        var closed = get(cfpPath(closedEvent.id));
        var open = get(cfpPath(openEvent.id));

        assertThat(closed.statusCode()).isEqualTo(200);
        assertThat(open.statusCode()).isEqualTo(200);
        assertThat(jsonTree(closed).get("status").asText()).isEqualTo("CLOSED");
        assertThat(jsonTree(open).get("status").asText()).isEqualTo("OPEN");
    }
}
