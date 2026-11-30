package com.dearrudam.draft.boundary;

import static com.dearrudam.draft.DraftRequirement.Rn.R1_1;
import static com.dearrudam.draft.DraftRequirement.Rn.R1_2;
import static com.dearrudam.draft.DraftRequirement.Rn.R1_3;
import static com.dearrudam.draft.DraftRequirement.Rn.R1_4;
import static com.dearrudam.draft.DraftRequirement.Rn.R1_5;
import static com.dearrudam.draft.DraftRequirement.Rn.R2_1;
import static com.dearrudam.draft.DraftRequirement.Rn.R2_2;
import static com.dearrudam.draft.DraftRequirement.Rn.R3_1;
import static com.dearrudam.draft.DraftRequirement.Rn.R3_2;
import static com.dearrudam.draft.DraftRequirement.Rn.R3_3;
import static com.dearrudam.draft.DraftRequirement.Rn.R4_1;
import static com.dearrudam.draft.DraftRequirement.Rn.R4_2;
import static com.dearrudam.draft.DraftRequirement.Rn.R4_3;
import static com.dearrudam.draft.DraftRequirement.Rn.R4_4;
import static com.dearrudam.draft.DraftRequirement.Rn.R4_5;
import static com.dearrudam.draft.DraftRequirement.Rn.R5_1;
import static com.dearrudam.draft.DraftRequirement.Rn.R5_2;
import static com.dearrudam.draft.DraftRequirement.Rn.R5_3;
import static com.dearrudam.draft.DraftRequirement.Rn.R6_1;

import com.dearrudam.draft.DraftRequirement;
import com.dearrudam.draft.control.Drafts;
import jakarta.annotation.security.RolesAllowed;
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
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.UUID;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/v1/drafts")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("SPEAKER")
public class DraftResource {

    @Inject
    Drafts drafts;

    @Inject
    JsonWebToken jwt;

    @GET
    @DraftRequirement({ R1_1, R1_2, R1_3, R1_4, R1_5, R6_1 })
    public DraftPageResponse listDrafts(@QueryParam("page") String page, @QueryParam("size") String size) {
        var pagination = Pagination.of(page, size);
        return DraftRepresentationMapper.page(drafts.list(jwt.getName(), pagination.page(), pagination.size()));
    }

    @POST
    @DraftRequirement({ R2_1, R2_2, R6_1 })
    public Response createDraft(@Valid @NotNull DraftCreateRequest request) {
        var draft = drafts.create(jwt.getName(), request.toInput());
        return Response.status(Response.Status.CREATED)
                .entity(DraftRepresentationMapper.draft(draft))
                .build();
    }

    @GET
    @Path("/{id}")
    @DraftRequirement({ R3_1, R3_2, R3_3, R6_1 })
    public DraftResponse getDraft(@PathParam("id") UUID id) {
        return DraftRepresentationMapper.draft(drafts.get(jwt.getName(), id));
    }

    @PUT
    @Path("/{id}")
    @DraftRequirement({ R4_1, R4_2, R4_3, R4_4, R4_5, R6_1 })
    public DraftResponse updateDraft(@PathParam("id") UUID id, @Valid @NotNull DraftUpdateRequest request) {
        return DraftRepresentationMapper.draft(drafts.update(jwt.getName(), id, request.toInput()));
    }

    @DELETE
    @Path("/{id}")
    @DraftRequirement({ R5_1, R5_2, R5_3, R6_1 })
    public Response deleteDraft(@PathParam("id") UUID id) {
        drafts.delete(jwt.getName(), id);
        return Response.noContent().build();
    }
}
