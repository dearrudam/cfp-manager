package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R6_1;
import static com.dearrudam.user.UserRequirement.Rn.R6_2;
import static com.dearrudam.user.UserRequirement.Rn.R7_1;
import static com.dearrudam.user.UserRequirement.Rn.R7_2;
import static com.dearrudam.user.UserRequirement.Rn.R7_3;
import static com.dearrudam.user.UserRequirement.Rn.R7_4;
import static com.dearrudam.user.UserRequirement.Rn.R8_1;
import static com.dearrudam.user.UserRequirement.Rn.R8_2;
import static com.dearrudam.user.UserRequirement.Rn.R8_3;
import static com.dearrudam.user.UserRequirement.Rn.R8_4;

import com.dearrudam.user.UserRequirement;
import com.dearrudam.user.control.OwnProfile;
import com.dearrudam.user.control.PublicProfile;
import io.quarkus.security.Authenticated;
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
import java.util.UUID;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/v1/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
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
    @UserRequirement({ R6_1, R6_2 })
    public AccountResponse getOwnProfile() {
        return UserRepresentationMapper.account(ownProfile.get(jwt.getName()));
    }

    @PUT
    @Path("/me")
    @Authenticated
    @UserRequirement({ R7_1, R7_2, R7_3, R7_4 })
    public AccountResponse updateOwnProfile(@Valid @NotNull ProfileUpdateRequest request) {
        return UserRepresentationMapper.account(ownProfile.update(jwt.getName(), request.toInput()));
    }

    @GET
    @Path("/{id}")
    @UserRequirement({ R8_1, R8_2, R8_3, R8_4 })
    public PublicProfileResponse getPublicProfile(@PathParam("id") UUID id) {
        return UserRepresentationMapper.publicProfile(publicProfile.byId(id));
    }
}
