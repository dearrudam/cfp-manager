package com.dearrudam.proposal.boundary;

import static com.dearrudam.proposal.ProposalRequirement.Rn.R1_1;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R1_2;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R1_3;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R1_4;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R1_5;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R1_6;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R1_7;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R2_1;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R2_2;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R2_3;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R2_4;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R2_5;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R2_6;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R3_1;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R3_2;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R3_3;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R4_1;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R4_2;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R4_3;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R4_4;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R4_5;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R4_6;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_1;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_2;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_3;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_4;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_5;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_6;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_7;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R5_8;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R6_1;
import static com.dearrudam.proposal.ProposalRequirement.Rn.R6_2;

import com.dearrudam.proposal.ProposalRequirement;
import com.dearrudam.proposal.control.Proposals;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.UUID;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/v1/proposals")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProposalResource {

    @Inject
    Proposals proposals;

    @Inject
    JsonWebToken jwt;

    @POST
    @RolesAllowed("SPEAKER")
    @ProposalRequirement({ R1_1, R1_2, R1_3, R1_4, R1_5, R1_6, R1_7, R6_1, R6_2 })
    public Response createProposal(@Valid @NotNull ProposalCreateRequest request) {
        var proposal = proposals.create(jwt.getName(), request.toInput());
        return Response.status(Response.Status.CREATED)
                .entity(ProposalRepresentationMapper.proposal(proposal))
                .build();
    }

    @GET
    @Path("/mine")
    @RolesAllowed("SPEAKER")
    @ProposalRequirement({ R2_1, R2_2, R2_3, R2_4, R2_5, R2_6, R6_1, R6_2 })
    public ProposalPageResponse listMyProposals(@QueryParam("page") String page, @QueryParam("size") String size) {
        var pagination = Pagination.of(page, size);
        return ProposalRepresentationMapper.page(proposals.list(jwt.getName(), pagination.page(), pagination.size()));
    }

    @GET
    @Path("/{id}")
    @Authenticated
    @ProposalRequirement({ R3_1, R3_2, R3_3, R6_1, R6_2 })
    public ProposalResponse getProposal(@PathParam("id") UUID id) {
        return ProposalRepresentationMapper.proposal(proposals.get(id));
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("SPEAKER")
    @ProposalRequirement({ R4_1, R4_2, R4_3, R4_4, R4_5, R4_6, R6_1, R6_2 })
    public ProposalResponse updateProposal(@PathParam("id") UUID id, @Valid @NotNull ProposalUpdateRequest request) {
        return ProposalRepresentationMapper.proposal(proposals.update(jwt.getName(), id, request.toInput()));
    }

    @POST
    @Path("/{id}/speakers")
    @RolesAllowed("SPEAKER")
    @ProposalRequirement({ R5_1, R5_2, R5_3, R5_4, R5_5, R5_6, R5_7, R5_8, R6_1, R6_2 })
    public Response addCoSpeaker(@PathParam("id") UUID id, @Valid @NotNull CoSpeakerAddRequest request) {
        var proposal = proposals.addCoSpeaker(jwt.getName(), id, request.userId());
        return Response.status(Response.Status.CREATED)
                .entity(ProposalRepresentationMapper.proposal(proposal))
                .build();
    }
}
