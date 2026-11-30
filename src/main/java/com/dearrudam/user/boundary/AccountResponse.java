package com.dearrudam.user.boundary;

import java.util.List;
import java.util.UUID;

public record AccountResponse(UUID id, String name, String email, List<String> roles, String bio) {
}
