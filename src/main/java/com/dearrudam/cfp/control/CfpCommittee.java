package com.dearrudam.cfp.control;

import com.dearrudam.cfp.entity.CfpCommitteeMember;
import com.dearrudam.cfp.entity.CfpCommitteeMemberRepository;
import com.dearrudam.user.control.UserNotFoundException;
import com.dearrudam.user.entity.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class CfpCommittee {

    @Inject
    CfpCommitteeMemberRepository members;

    @Inject
    UserRepository users;

    @Inject
    CfpAccess access;

    public List<CfpCommitteeMember> list(UUID eventId) {
        var cfp = access.cfpByEventId(eventId);
        return members.listByCfpIdOrderedByUserName(cfp.id);
    }

    @Transactional
    public CfpCommitteeMember add(String callerEmail, UUID eventId, UUID userId) {
        var cfp = access.ownedCfp(callerEmail, eventId);
        var user = users.findByIdOptional(userId).orElseThrow(UserNotFoundException::new);
        if (members.findByCfpIdAndUserId(cfp.id, userId).isPresent()) {
            throw new CfpConflictException("committee member already exists");
        }
        var member = new CfpCommitteeMember();
        member.id = UUID.randomUUID();
        member.cfp = cfp;
        member.user = user;
        members.persist(member);
        return member;
    }

    @Transactional
    public void remove(String callerEmail, UUID eventId, UUID userId) {
        var cfp = access.ownedCfp(callerEmail, eventId);
        var member = members.findByCfpIdAndUserId(cfp.id, userId).orElseThrow(CommitteeMemberNotFoundException::new);
        if (members.countByCfpId(cfp.id) == 1) {
            throw new CfpConflictException("cannot remove last committee member");
        }
        members.delete(member);
    }
}
