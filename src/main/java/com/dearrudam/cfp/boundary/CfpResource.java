package com.dearrudam.cfp.boundary;

import static com.dearrudam.cfp.CfpRequirement.Rn.R1_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R1_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R1_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R1_4;
import static com.dearrudam.cfp.CfpRequirement.Rn.R1_5;
import static com.dearrudam.cfp.CfpRequirement.Rn.R2_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R2_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R2_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R2_4;
import static com.dearrudam.cfp.CfpRequirement.Rn.R2_5;
import static com.dearrudam.cfp.CfpRequirement.Rn.R2_6;
import static com.dearrudam.cfp.CfpRequirement.Rn.R2_7;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_4;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_5;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_6;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_7;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_8;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_9;
import static com.dearrudam.cfp.CfpRequirement.Rn.R3_10;
import static com.dearrudam.cfp.CfpRequirement.Rn.R4_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R4_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R4_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R4_4;
import static com.dearrudam.cfp.CfpRequirement.Rn.R4_5;
import static com.dearrudam.cfp.CfpRequirement.Rn.R5_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R5_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R5_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R5_4;
import static com.dearrudam.cfp.CfpRequirement.Rn.R6_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R6_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R6_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R6_4;
import static com.dearrudam.cfp.CfpRequirement.Rn.R6_5;
import static com.dearrudam.cfp.CfpRequirement.Rn.R6_6;
import static com.dearrudam.cfp.CfpRequirement.Rn.R7_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R7_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R7_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R7_4;
import static com.dearrudam.cfp.CfpRequirement.Rn.R7_5;
import static com.dearrudam.cfp.CfpRequirement.Rn.R7_6;
import static com.dearrudam.cfp.CfpRequirement.Rn.R8_1;
import static com.dearrudam.cfp.CfpRequirement.Rn.R8_2;
import static com.dearrudam.cfp.CfpRequirement.Rn.R8_3;
import static com.dearrudam.cfp.CfpRequirement.Rn.R8_4;
import static com.dearrudam.cfp.CfpRequirement.Rn.R8_5;

import com.dearrudam.cfp.CfpRequirement;
import com.dearrudam.cfp.control.CfpCommittee;
import com.dearrudam.cfp.control.CfpLifecycle;
import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.UUID;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/v1/events/{eventId}/cfp")
@Produces(MediaType.APPLICATION_JSON)
public class CfpResource {

    @Inject
    CfpLifecycle lifecycle;

    @Inject
    CfpCommittee committee;

    @Inject
    CfpRequestBodies bodies;

    @Inject
    JsonWebToken jwt;

    @GET
    @CfpRequirement({ R1_1, R1_2, R1_3, R1_4, R1_5 })
    public CfpResponse getCfp(@PathParam("eventId") UUID eventId) {
        return CfpRepresentationMapper.cfp(lifecycle.byEventId(eventId));
    }

    @POST
    @Consumes(MediaType.WILDCARD)
    @Authenticated
    @CfpRequirement({ R2_1, R2_2, R2_3, R2_4, R2_5, R2_6, R2_7 })
    public Response createCfp(@PathParam("eventId") UUID eventId, String body) {
        var request = bodies.read(body, CfpCreateRequest.class);
        var cfp = lifecycle.create(jwt.getName(), eventId, CfpCreateRequest.deadlineOf(request));
        return Response.status(Response.Status.CREATED)
                .entity(CfpRepresentationMapper.cfp(cfp))
                .build();
    }

    @POST
    @Path("/open")
    @Consumes(MediaType.WILDCARD)
    @Authenticated
    @CfpRequirement({ R3_1, R3_2, R3_3, R3_4, R3_5, R3_6, R3_7, R3_8, R3_9, R3_10 })
    public CfpResponse openCfp(@PathParam("eventId") UUID eventId, String body) {
        var request = bodies.read(body, CfpOpenRequest.class);
        return CfpRepresentationMapper.cfp(lifecycle.open(jwt.getName(), eventId, CfpOpenRequest.deadlineOf(request)));
    }

    @POST
    @Path("/close")
    @Authenticated
    @CfpRequirement({ R4_1, R4_2, R4_3, R4_4, R4_5 })
    public CfpResponse closeCfp(@PathParam("eventId") UUID eventId) {
        return CfpRepresentationMapper.cfp(lifecycle.close(jwt.getName(), eventId));
    }

    @PUT
    @Consumes(MediaType.WILDCARD)
    @Authenticated
    @CfpRequirement({ R8_1, R8_2, R8_3, R8_4, R8_5 })
    public CfpResponse updateDeadline(@PathParam("eventId") UUID eventId, String body) {
        var request = bodies.read(body, CfpUpdateRequest.class);
        return CfpRepresentationMapper.cfp(
                lifecycle.updateDeadline(jwt.getName(), eventId, CfpUpdateRequest.deadlineOf(request)));
    }

    @GET
    @Path("/committee")
    @CfpRequirement({ R5_1, R5_2, R5_3, R5_4 })
    public List<CommitteeMemberResponse> listCommittee(@PathParam("eventId") UUID eventId) {
        return CfpRepresentationMapper.members(committee.list(eventId));
    }

    @POST
    @Path("/committee")
    @Consumes(MediaType.APPLICATION_JSON)
    @Authenticated
    @CfpRequirement({ R6_1, R6_2, R6_3, R6_4, R6_5, R6_6 })
    public Response addCommitteeMember(@PathParam("eventId") UUID eventId,
            @Valid @NotNull CommitteeMemberAddRequest request) {
        var member = committee.add(jwt.getName(), eventId, request.userId());
        return Response.status(Response.Status.CREATED)
                .entity(CfpRepresentationMapper.member(member))
                .build();
    }

    @DELETE
    @Path("/committee/{userId}")
    @Authenticated
    @CfpRequirement({ R7_1, R7_2, R7_3, R7_4, R7_5, R7_6 })
    public Response removeCommitteeMember(@PathParam("eventId") UUID eventId, @PathParam("userId") UUID userId) {
        committee.remove(jwt.getName(), eventId, userId);
        return Response.noContent().build();
    }
}
