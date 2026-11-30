package com.dearrudam.proposal.boundary;

import java.util.List;

public record ProposalPageResponse(List<ProposalResponse> items, int page, int size, long totalItems, long totalPages) {
}
