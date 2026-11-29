package com.dearrudam.user.boundary;

import com.dearrudam.user.UserRequirement;
import com.dearrudam.user.UserRequirement.Rn;
import com.dearrudam.user.control.OwnProfile;
import com.dearrudam.user.control.PublicProfile;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/v1/users")
@Produces(MediaType.APPLICATION_JSON)
public class UserResource {

    @Inject
    OwnProfile ownProfile;

    @Inject
    PublicProfile publicProfile;

    @Inject
    JsonWebToken jwt;

    @GET
    @Path("/me")
    @Authenticated
    @UserRequirement({ Rn.R6_1, Rn.R6_2 })
    public AccountResponse getOwnProfile() {
        return UserMapper.account(ownProfile.profile(jwt.getName()));
    }

    @PUT
    @Path("/me")
    @Authenticated
    @Consumes(MediaType.APPLICATION_JSON)
    @UserRequirement({ Rn.R7_1, Rn.R7_2, Rn.R7_3, Rn.R7_4 })
    public AccountResponse updateOwnProfile(@Valid @NotNull ProfileUpdateRequest request) {
        return UserMapper.account(ownProfile.update(jwt.getName(), request.name(), request.bio()));
    }

    @GET
    @Path("/{id}")
    @PermitAll
    @UserRequirement({ Rn.R8_1, Rn.R8_2, Rn.R8_3, Rn.R8_4 })
    public PublicProfileResponse getPublicProfile(@PathParam("id") long id) {
        return UserMapper.publicProfile(publicProfile.byId(id));
    }
}
