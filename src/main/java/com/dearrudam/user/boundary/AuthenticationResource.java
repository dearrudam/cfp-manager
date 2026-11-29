package com.dearrudam.user.boundary;

import com.dearrudam.user.UserRequirement;
import com.dearrudam.user.UserRequirement.Rn;
import com.dearrudam.user.control.UserLogin;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestResponse;

@Path("/api/v1/auth")
@Produces(MediaType.APPLICATION_JSON)
public class AuthenticationResource {

    @Inject
    UserLogin userLogin;

    @POST
    @Path("/login")
    @PermitAll
    @Consumes(MediaType.APPLICATION_JSON)
    @UserRequirement({ Rn.R5_1, Rn.R5_2, Rn.R5_3, Rn.R5_4 })
    public RestResponse<LoginResponse> login(@Valid @NotNull LoginRequest request) {
        return RestResponse.ResponseBuilder.ok(UserMapper.login(userLogin.login(request.email(), request.password())))
                .header("Cache-Control", "no-store")
                .header("Pragma", "no-cache")
                .build();
    }
}
