package com.dearrudam.user.boundary;

import com.dearrudam.user.entity.Role;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AccountResponse(
        Long id,
        String name,
        String email,
        List<Role> roles,
        String bio,
        Instant createdAt) {
}
