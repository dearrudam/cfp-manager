package com.dearrudam.user.boundary;

import java.util.List;
import java.util.UUID;

public record PublicProfileResponse(UUID id, String name, List<String> roles, String bio) {
}
