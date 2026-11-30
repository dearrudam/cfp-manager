package com.dearrudam.proposal.control;

import java.util.List;

public record ProposalPage(List<ProposalView> items, int page, int size, long totalItems, long totalPages) {
}
