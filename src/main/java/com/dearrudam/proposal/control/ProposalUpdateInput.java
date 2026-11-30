package com.dearrudam.proposal.control;

import com.dearrudam.proposal.entity.TalkLevel;

public record ProposalUpdateInput(String title, String abstractText, TalkLevel level, int durationMinutes) {
}
