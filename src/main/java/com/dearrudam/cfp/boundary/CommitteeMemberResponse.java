package com.dearrudam.cfp.boundary;

import java.util.UUID;

public record CommitteeMemberResponse(UUID id, UUID userId, String name) {
}
