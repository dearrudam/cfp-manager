package com.dearrudam.user.boundary;

import com.dearrudam.user.UserRequirement;
import com.dearrudam.user.UserRequirement.Rn;
import com.dearrudam.user.control.UserDirectory;
import com.dearrudam.user.control.UserRegistration;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.resteasy.reactive.RestResponse;

@Path("/api/v1/speakers")
@Produces(MediaType.APPLICATION_JSON)
public class SpeakerResource {

    @Inject
    UserRegistration registration;

    @Inject
    UserDirectory directory;

    @Inject
    JsonWebToken jwt;

    @POST
    @PermitAll
    @Consumes(MediaType.APPLICATION_JSON)
    @UserRequirement({ Rn.R1_1, Rn.R1_2, Rn.R1_3, Rn.R1_4, Rn.R1_5, Rn.R1_6, Rn.R1_7 })
    public RestResponse<AccountResponse> registerSpeaker(@Valid @NotNull RegistrationRequest request) {
        var outcome = registration.registerSpeaker(request.name(), request.email(), request.password(), request.bio());
        var status = outcome.created() ? Response.Status.CREATED : Response.Status.OK;
        return RestResponse.status(status, UserMapper.account(outcome.user()));
    }

    @GET
    @PermitAll
    @UserRequirement({ Rn.R3_1, Rn.R3_2, Rn.R3_3, Rn.R3_4 })
    public List<UserSummaryResponse> listSpeakers() {
        return directory.speakers(jwt.getName()).stream()
                .map(UserMapper::summary)
                .toList();
    }
}
