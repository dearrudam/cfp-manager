package com.dearrudam.proposal.boundary;

import com.dearrudam.proposal.control.ProposalPage;
import com.dearrudam.proposal.control.ProposalView;
import com.dearrudam.user.entity.User;

interface ProposalRepresentationMapper {

    static ProposalResponse proposal(ProposalView view) {
        var proposal = view.proposal();
        return new ProposalResponse(
                proposal.id,
                proposal.title,
                proposal.abstractText,
                proposal.level.name(),
                proposal.durationMinutes,
                proposal.status.name(),
                proposal.cfp.id,
                proposal.cfp.event.id,
                user(proposal.owner),
                view.speakers().stream().map(ProposalRepresentationMapper::user).toList(),
                proposal.draft == null ? null : proposal.draft.id);
    }

    static ProposalPageResponse page(ProposalPage page) {
        var items = page.items().stream().map(ProposalRepresentationMapper::proposal).toList();
        return new ProposalPageResponse(items, page.page(), page.size(), page.totalItems(), page.totalPages());
    }

    static UserReferenceResponse user(User user) {
        return new UserReferenceResponse(user.id, user.name);
    }
}
