package com.dearrudam.draft.control;

import com.dearrudam.draft.entity.Draft;
import com.dearrudam.draft.entity.DraftRepository;
import com.dearrudam.user.control.EmailNormalization;
import com.dearrudam.user.control.UnknownAccountException;
import com.dearrudam.user.entity.User;
import com.dearrudam.user.entity.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.List;

@ApplicationScoped
public class OwnDrafts {

    @Inject
    DraftRepository drafts;

    @Inject
    UserRepository users;

    public List<Draft> list(String ownerEmail) {
        return drafts.findByOwnerEmail(normalize(ownerEmail));
    }

    @Transactional
    public Draft create(String ownerEmail, String title, String abstractText, Draft.Level level, int durationMinutes) {
        var now = Instant.now();
        var draft = new Draft();
        draft.owner = owner(ownerEmail);
        draft.title = title;
        draft.abstractText = abstractText;
        draft.level = level;
        draft.durationMinutes = durationMinutes;
        draft.createdAt = now;
        draft.updatedAt = now;
        drafts.persist(draft);
        return draft;
    }

    public Draft get(String ownerEmail, long id) {
        return ownedDraft(ownerEmail, id);
    }

    @Transactional
    public Draft update(String ownerEmail, long id, String title, String abstractText, Draft.Level level,
            Integer durationMinutes) {
        var draft = ownedDraft(ownerEmail, id);
        var changed = false;
        if (title != null) {
            draft.title = title;
            changed = true;
        }
        if (abstractText != null) {
            draft.abstractText = abstractText;
            changed = true;
        }
        if (level != null) {
            draft.level = level;
            changed = true;
        }
        if (durationMinutes != null) {
            draft.durationMinutes = durationMinutes;
            changed = true;
        }
        if (changed) {
            draft.updatedAt = Instant.now();
        }
        return draft;
    }

    @Transactional
    public void delete(String ownerEmail, long id) {
        var draft = ownedDraft(ownerEmail, id);
        drafts.delete(draft);
    }

    Draft ownedDraft(String ownerEmail, long id) {
        var draft = drafts.findByIdWithOwner(id)
                .orElseThrow(DraftNotFoundException::new);
        if (!draft.owner.email.equals(normalize(ownerEmail))) {
            throw new DraftAccessDeniedException();
        }
        return draft;
    }

    User owner(String ownerEmail) {
        return users.findByEmail(normalize(ownerEmail))
                .orElseThrow(UnknownAccountException::new);
    }

    String normalize(String email) {
        return EmailNormalization.normalize(email);
    }
}
