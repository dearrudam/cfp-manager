package com.dearrudam.event.boundary;

import static com.dearrudam.event.EventRequirement.Rn.R1_1;
import static com.dearrudam.event.EventRequirement.Rn.R1_2;
import static com.dearrudam.event.EventRequirement.Rn.R1_3;
import static com.dearrudam.event.EventRequirement.Rn.R1_4;
import static com.dearrudam.event.EventRequirement.Rn.R1_5;
import static com.dearrudam.event.EventRequirement.Rn.R1_6;
import static com.dearrudam.event.EventRequirement.Rn.R2_1;
import static com.dearrudam.event.EventRequirement.Rn.R2_2;
import static com.dearrudam.event.EventRequirement.Rn.R2_3;
import static com.dearrudam.event.EventRequirement.Rn.R3_1;
import static com.dearrudam.event.EventRequirement.Rn.R3_2;
import static com.dearrudam.event.EventRequirement.Rn.R3_3;
import static com.dearrudam.event.EventRequirement.Rn.R3_4;

import com.dearrudam.event.EventRequirement;
import com.dearrudam.event.control.EventCatalog;
import com.dearrudam.event.control.EventRegistration;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.UUID;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/v1/events")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EventResource {

    @Inject
    EventCatalog catalog;

    @Inject
    EventRegistration registration;

    @Inject
    JsonWebToken jwt;

    @GET
    @EventRequirement({ R1_1, R1_2, R1_3, R1_4, R1_5, R1_6 })
    public EventSummaryPage listEvents(@QueryParam("page") String page, @QueryParam("size") String size) {
        var pagination = Pagination.of(page, size);
        return EventRepresentationMapper.page(catalog.page(pagination.page(), pagination.size()));
    }

    @GET
    @Path("/{id}")
    @EventRequirement({ R2_1, R2_2, R2_3 })
    public EventDetails getEvent(@PathParam("id") UUID id) {
        return EventRepresentationMapper.details(catalog.byId(id));
    }

    @POST
    @RolesAllowed("COORDINATOR")
    @EventRequirement({ R3_1, R3_2, R3_3, R3_4 })
    public Response createEvent(@Valid @NotNull EventCreateRequest request) {
        var event = registration.create(jwt.getName(), request.toInput());
        return Response.status(Response.Status.CREATED)
                .entity(EventRepresentationMapper.details(event))
                .build();
    }
}
