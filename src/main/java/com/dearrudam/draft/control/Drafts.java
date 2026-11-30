package com.dearrudam.draft.control;

import com.dearrudam.draft.entity.Draft;
import com.dearrudam.draft.entity.DraftRepository;
import com.dearrudam.user.entity.User;
import com.dearrudam.user.entity.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class Drafts {

    @Inject
    DraftRepository drafts;

    @Inject
    UserRepository users;

    public DraftPage list(String callerEmail, int page, int size) {
        var owner = ownerFor(callerEmail);
        var totalItems = drafts.countByOwner(owner.id);
        var totalPages = totalItems == 0 ? 0 : (totalItems + size - 1) / size;
        List<Draft> items = List.of();
        if (totalPages > 0 && page <= totalPages) {
            items = drafts.pageByOwner(owner.id, page - 1, size);
        }
        return new DraftPage(items, page, size, totalItems, totalPages);
    }

    @Transactional
    public Draft create(String callerEmail, DraftCreateInput input) {
        var owner = ownerFor(callerEmail);
        var draft = new Draft();
        draft.id = UUID.randomUUID();
        draft.owner = owner;
        draft.title = input.title();
        draft.abstractText = input.abstractText();
        draft.level = input.level();
        draft.durationMinutes = input.durationMinutes();
        draft.createdAt = Instant.now();
        drafts.persist(draft);
        return draft;
    }

    public Draft get(String callerEmail, UUID id) {
        return ownedDraft(id, ownerFor(callerEmail));
    }

    @Transactional
    public Draft update(String callerEmail, UUID id, DraftUpdateInput input) {
        if (lacksMutableFields(input)) {
            throw new InvalidDraftInputException("request", "at least one non-null mutable field is required");
        }
        var draft = ownedDraft(id, ownerFor(callerEmail));
        if (input.title() != null) {
            draft.title = input.title();
        }
        if (input.abstractText() != null) {
            draft.abstractText = input.abstractText();
        }
        if (input.level() != null) {
            draft.level = input.level();
        }
        if (input.durationMinutes() != null) {
            draft.durationMinutes = input.durationMinutes();
        }
        return draft;
    }

    @Transactional
    public void delete(String callerEmail, UUID id) {
        drafts.delete(ownedDraft(id, ownerFor(callerEmail)));
    }

    boolean lacksMutableFields(DraftUpdateInput input) {
        return input.title() == null && input.abstractText() == null && input.level() == null && input.durationMinutes() == null;
    }

    User ownerFor(String callerEmail) {
        return users.findByEmail(callerEmail).orElseThrow(DraftForbiddenException::new);
    }

    Draft ownedDraft(UUID id, User owner) {
        var draft = drafts.findByIdOptional(id).orElseThrow(DraftNotFoundException::new);
        if (!draft.owner.id.equals(owner.id)) {
            throw new DraftForbiddenException();
        }
        return draft;
    }
}
