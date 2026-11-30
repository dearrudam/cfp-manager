package com.dearrudam.user.boundary;

import java.util.List;

public record UserSummaryPage(List<UserSummary> items, int page, int size, long totalItems, long totalPages) {
}
