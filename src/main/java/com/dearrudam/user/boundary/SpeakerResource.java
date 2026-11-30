package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R1_1;
import static com.dearrudam.user.UserRequirement.Rn.R1_2;
import static com.dearrudam.user.UserRequirement.Rn.R1_3;
import static com.dearrudam.user.UserRequirement.Rn.R1_4;
import static com.dearrudam.user.UserRequirement.Rn.R1_5;
import static com.dearrudam.user.UserRequirement.Rn.R1_6;
import static com.dearrudam.user.UserRequirement.Rn.R1_7;
import static com.dearrudam.user.UserRequirement.Rn.R3_1;
import static com.dearrudam.user.UserRequirement.Rn.R3_2;
import static com.dearrudam.user.UserRequirement.Rn.R3_3;
import static com.dearrudam.user.UserRequirement.Rn.R3_4;
import static com.dearrudam.user.UserRequirement.Rn.R3_5;
import static com.dearrudam.user.UserRequirement.Rn.R3_6;
import static com.dearrudam.user.UserRequirement.Rn.R3_7;

import com.dearrudam.user.UserRequirement;
import com.dearrudam.user.control.AccountRegistration;
import com.dearrudam.user.control.UserDirectory;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/v1/speakers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SpeakerResource {

    @Inject
    AccountRegistration registration;

    @Inject
    UserDirectory directory;

    @Inject
    SecurityIdentity identity;

    @Inject
    JsonWebToken jwt;

    @POST
    @UserRequirement({ R1_1, R1_2, R1_3, R1_4, R1_5, R1_6, R1_7 })
    public Response registerSpeaker(@Valid @NotNull RegistrationRequest request) {
        var result = registration.registerSpeaker(request.toInput());
        var status = result.created() ? Response.Status.CREATED : Response.Status.OK;
        return Response.status(status)
                .entity(UserRepresentationMapper.account(result.user()))
                .build();
    }

    @GET
    @UserRequirement({ R3_1, R3_2, R3_3, R3_4, R3_5, R3_6, R3_7 })
    public UserSummaryPage listSpeakers(@QueryParam("page") String page, @QueryParam("size") String size) {
        var pagination = Pagination.of(page, size);
        var listing = directory.speakers(callerEmail(), pagination.page(), pagination.size());
        return UserRepresentationMapper.page(listing);
    }

    String callerEmail() {
        return identity.isAnonymous() ? null : jwt.getName();
    }
}
