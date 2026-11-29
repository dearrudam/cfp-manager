package com.dearrudam.event.boundary;

import com.dearrudam.event.EventRequirement;
import com.dearrudam.event.EventRequirement.Rn;
import com.dearrudam.event.control.EventDirectory;
import com.dearrudam.event.control.EventRegistration;
import jakarta.annotation.security.PermitAll;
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
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.resteasy.reactive.RestResponse;

@Path("/api/events")
@Produces(MediaType.APPLICATION_JSON)
public class EventResource {

    @Inject
    EventRegistration registration;

    @Inject
    EventDirectory directory;

    @Inject
    JsonWebToken jwt;

    @POST
    @RolesAllowed("COORDINATOR")
    @Consumes(MediaType.APPLICATION_JSON)
    @EventRequirement({ Rn.R3_1, Rn.R3_2, Rn.R3_3, Rn.R3_4 })
    public RestResponse<EventResponse> createEvent(@Valid @NotNull EventCreationRequest request) {
        var event = registration.register(
                request.name(), request.description(), request.startAt(), request.endAt(), jwt.getName());
        return RestResponse.status(Response.Status.CREATED, EventMapper.response(event));
    }

    @GET
    @PermitAll
    @EventRequirement({ Rn.R1_1, Rn.R1_2, Rn.R1_3 })
    public List<EventResponse> listEvents() {
        return directory.all().stream()
                .map(EventMapper::response)
                .toList();
    }

    @GET
    @Path("/{id}")
    @PermitAll
    @EventRequirement({ Rn.R2_1, Rn.R2_2, Rn.R2_3 })
    public EventResponse getEvent(@PathParam("id") long id) {
        return EventMapper.response(directory.byId(id));
    }
}
