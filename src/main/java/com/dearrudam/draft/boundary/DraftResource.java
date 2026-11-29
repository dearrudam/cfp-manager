package com.dearrudam.draft.boundary;

import com.dearrudam.draft.DraftRequirement;
import com.dearrudam.draft.DraftRequirement.Rn;
import com.dearrudam.draft.control.OwnDrafts;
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
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.resteasy.reactive.RestResponse;

@Path("/api/drafts")
@Produces(MediaType.APPLICATION_JSON)
public class DraftResource {

    @Inject
    OwnDrafts drafts;

    @Inject
    JsonWebToken jwt;

    @GET
    @RolesAllowed("SPEAKER")
    @DraftRequirement({ Rn.R1_1, Rn.R1_2, Rn.R6_1 })
    public List<DraftResponse> listDrafts() {
        return drafts.list(jwt.getName()).stream()
                .map(DraftMapper::response)
                .toList();
    }

    @POST
    @RolesAllowed("SPEAKER")
    @Consumes(MediaType.APPLICATION_JSON)
    @DraftRequirement({ Rn.R2_1, Rn.R2_2, Rn.R6_1 })
    public RestResponse<DraftResponse> createDraft(@Valid @NotNull DraftCreateRequest request) {
        var draft = drafts.create(
                jwt.getName(),
                request.title(),
                request.abstractText(),
                DraftMapper.level(request.level()),
                request.durationMinutes());
        return RestResponse.status(Response.Status.CREATED, DraftMapper.response(draft));
    }

    @GET
    @Path("/{id}")
    @RolesAllowed("SPEAKER")
    @DraftRequirement({ Rn.R3_1, Rn.R3_2, Rn.R3_3, Rn.R6_1 })
    public DraftResponse getDraft(@PathParam("id") long id) {
        return DraftMapper.response(drafts.get(jwt.getName(), id));
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("SPEAKER")
    @Consumes(MediaType.APPLICATION_JSON)
    @DraftRequirement({ Rn.R4_1, Rn.R4_2, Rn.R4_3, Rn.R4_4, Rn.R6_1 })
    public DraftResponse updateDraft(@PathParam("id") long id, @Valid @NotNull DraftUpdateRequest request) {
        var draft = drafts.update(
                jwt.getName(),
                id,
                request.title(),
                request.abstractText(),
                DraftMapper.level(request.level()),
                request.durationMinutes());
        return DraftMapper.response(draft);
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("SPEAKER")
    @DraftRequirement({ Rn.R5_1, Rn.R5_2, Rn.R5_3, Rn.R6_1 })
    public Response deleteDraft(@PathParam("id") long id) {
        drafts.delete(jwt.getName(), id);
        return Response.noContent().build();
    }
}
