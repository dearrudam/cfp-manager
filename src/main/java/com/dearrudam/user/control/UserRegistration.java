package com.dearrudam.user.control;

import com.dearrudam.user.entity.Role;
import com.dearrudam.user.entity.User;
import com.dearrudam.user.entity.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Instant;

@ApplicationScoped
public class UserRegistration {

    @Inject
    UserRepository users;

    @Transactional
    public RegistrationOutcome registerSpeaker(String name, String email, String password, String bio) {
        return register(name, email, password, bio, Role.SPEAKER);
    }

    @Transactional
    public RegistrationOutcome registerCoordinator(String name, String email, String password, String bio) {
        return register(name, email, password, bio, Role.COORDINATOR);
    }

    RegistrationOutcome register(String name, String email, String password, String bio, Role role) {
        var normalizedEmail = EmailNormalization.normalize(email);
        var existing = users.findByEmail(normalizedEmail);
        if (existing.isPresent()) {
            return addRole(existing.get(), name, password, bio, role);
        }
        return createAccount(name, normalizedEmail, password, bio, role);
    }

    RegistrationOutcome addRole(User user, String name, String password, String bio, Role role) {
        if (!PasswordHashing.matches(password, user.passwordHash)) {
            throw new InvalidCredentialsException();
        }
        if (PasswordHashing.requiresUpgrade(user.passwordHash)) {
            user.passwordHash = PasswordHashing.hash(password);
        }
        user.name = name;
        if (bio != null) {
            user.bio = bio;
        }
        user.roles.add(role);
        return new RegistrationOutcome(user, false);
    }

    RegistrationOutcome createAccount(String name, String email, String password, String bio, Role role) {
        var user = new User();
        user.name = name;
        user.email = email;
        user.passwordHash = PasswordHashing.hash(password);
        user.bio = bio;
        user.createdAt = Instant.now();
        user.roles.add(role);
        users.persist(user);
        return new RegistrationOutcome(user, true);
    }

    public record RegistrationOutcome(User user, boolean created) {
    }
}
