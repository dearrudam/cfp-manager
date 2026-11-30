package com.dearrudam.draft.boundary;

import com.dearrudam.draft.entity.Draft;
import com.dearrudam.draft.entity.DraftRepository;
import com.dearrudam.user.entity.Role;
import com.dearrudam.user.entity.User;
import com.dearrudam.user.entity.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@ApplicationScoped
public class DraftTestFixture {

    @Inject
    DraftRepository drafts;

    @Inject
    UserRepository users;

    @Transactional
    public void reset() {
        drafts.deleteAll();
        users.deleteAll();
    }

    @Transactional
    public User createUser(String name, String email, Role... roles) {
        var user = new User();
        user.id = UUID.randomUUID();
        user.name = name;
        user.email = email.strip().toLowerCase(Locale.ROOT);
        user.passwordHash = "password-hash";
        user.roles = new HashSet<>(Set.of(roles));
        users.persist(user);
        return user;
    }

    @Transactional
    public Draft createDraft(User owner, String title, Instant createdAt) {
        return createDraft(owner, title, "Abstract for " + title, Draft.Level.BEGINNER, 45, createdAt);
    }

    @Transactional
    public Draft createDraft(User owner, String title, String abstractText, Draft.Level level, int durationMinutes,
            Instant createdAt) {
        var draft = new Draft();
        draft.id = UUID.randomUUID();
        draft.owner = owner;
        draft.title = title;
        draft.abstractText = abstractText;
        draft.level = level;
        draft.durationMinutes = durationMinutes;
        draft.createdAt = createdAt;
        drafts.persist(draft);
        return draft;
    }

    public Optional<Draft> findById(UUID id) {
        return drafts.findByIdOptional(id);
    }

    public long count() {
        return drafts.count();
    }
}
