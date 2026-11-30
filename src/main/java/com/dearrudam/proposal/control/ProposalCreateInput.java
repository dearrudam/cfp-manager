package com.dearrudam.proposal.control;

import com.dearrudam.proposal.entity.TalkLevel;
import java.util.UUID;

public record ProposalCreateInput(UUID eventId, String title, String abstractText, TalkLevel level, int durationMinutes,
        boolean saveAsDraft) {
}
