package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R2_1;
import static com.dearrudam.user.UserRequirement.Rn.R2_2;
import static com.dearrudam.user.UserRequirement.Rn.R2_3;
import static com.dearrudam.user.UserRequirement.Rn.R2_4;
import static com.dearrudam.user.UserRequirement.Rn.R2_5;
import static com.dearrudam.user.UserRequirement.Rn.R2_6;
import static com.dearrudam.user.UserRequirement.Rn.R2_7;
import static com.dearrudam.user.UserRequirement.Rn.R4_1;
import static com.dearrudam.user.UserRequirement.Rn.R4_2;
import static com.dearrudam.user.UserRequirement.Rn.R4_3;
import static com.dearrudam.user.UserRequirement.Rn.R4_4;
import static com.dearrudam.user.UserRequirement.Rn.R4_5;
import static com.dearrudam.user.UserRequirement.Rn.R4_6;
import static com.dearrudam.user.UserRequirement.Rn.R4_7;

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

@Path("/api/v1/coordinators")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CoordinatorResource {

    @Inject
    AccountRegistration registration;

    @Inject
    UserDirectory directory;

    @Inject
    SecurityIdentity identity;

    @Inject
    JsonWebToken jwt;

    @POST
    @UserRequirement({ R2_1, R2_2, R2_3, R2_4, R2_5, R2_6, R2_7 })
    public Response registerCoordinator(@Valid @NotNull RegistrationRequest request) {
        var result = registration.registerCoordinator(request.toInput());
        var status = result.created() ? Response.Status.CREATED : Response.Status.OK;
        return Response.status(status)
                .entity(UserRepresentationMapper.account(result.user()))
                .build();
    }

    @GET
    @UserRequirement({ R4_1, R4_2, R4_3, R4_4, R4_5, R4_6, R4_7 })
    public UserSummaryPage listCoordinators(@QueryParam("page") String page, @QueryParam("size") String size) {
        var pagination = Pagination.of(page, size);
        var listing = directory.coordinators(callerEmail(), pagination.page(), pagination.size());
        return UserRepresentationMapper.page(listing);
    }

    String callerEmail() {
        return identity.isAnonymous() ? null : jwt.getName();
    }
}
