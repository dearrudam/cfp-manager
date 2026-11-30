package com.dearrudam.proposal.control;

import com.dearrudam.proposal.entity.Proposal;
import com.dearrudam.user.entity.User;
import java.util.List;

public record ProposalView(Proposal proposal, List<User> speakers) {
}
