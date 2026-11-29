package com.dearrudam.user.boundary;

import com.dearrudam.user.entity.Role;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PublicProfileResponse(
        Long id,
        String name,
        List<Role> roles,
        String bio) {
}
