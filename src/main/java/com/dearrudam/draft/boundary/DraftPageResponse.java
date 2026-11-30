package com.dearrudam.draft.boundary;

import java.util.List;

public record DraftPageResponse(List<DraftResponse> items, int page, int size, long totalItems, long totalPages) {
}
