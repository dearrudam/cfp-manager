package com.dearrudam.cfp.boundary;

import com.dearrudam.cfp.entity.Cfp;
import com.dearrudam.cfp.entity.CfpCommitteeMember;
import java.time.Instant;
import java.util.List;

interface CfpRepresentationMapper {

    static CfpResponse cfp(Cfp cfp) {
        return new CfpResponse(cfp.id, cfp.event.id, cfp.status.name(), cfp.submissionDeadline,
                cfp.acceptsSubmissionsAt(Instant.now()), cfp.openedAt, cfp.closedAt);
    }

    static CommitteeMemberResponse member(CfpCommitteeMember member) {
        return new CommitteeMemberResponse(member.id, member.user.id, member.user.name);
    }

    static List<CommitteeMemberResponse> members(List<CfpCommitteeMember> members) {
        return members.stream().map(CfpRepresentationMapper::member).toList();
    }
}
