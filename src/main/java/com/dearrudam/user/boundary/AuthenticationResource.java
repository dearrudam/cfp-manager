package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R5_1;
import static com.dearrudam.user.UserRequirement.Rn.R5_2;
import static com.dearrudam.user.UserRequirement.Rn.R5_3;
import static com.dearrudam.user.UserRequirement.Rn.R5_4;

import com.dearrudam.user.UserRequirement;
import com.dearrudam.user.control.AccountAuthentication;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/v1/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthenticationResource {

    @Inject
    AccountAuthentication authentication;

    @POST
    @Path("/login")
    @UserRequirement({ R5_1, R5_2, R5_3, R5_4 })
    public Response login(@Valid @NotNull LoginRequest request) {
        var accessToken = authentication.login(request.toInput());
        return Response.ok(OAuth2TokenResponse.from(accessToken))
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .header("Pragma", "no-cache")
                .build();
    }
}
