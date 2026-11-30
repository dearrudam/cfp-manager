package com.dearrudam.user.control;

import com.dearrudam.user.entity.Role;
import com.dearrudam.user.entity.User;
import com.dearrudam.user.entity.UserRepository;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@ApplicationScoped
public class AccountRegistration {

    @Inject
    UserRepository users;

    @Transactional
    public RegistrationResult registerSpeaker(RegistrationInput input) {
        return register(input, Role.SPEAKER);
    }

    @Transactional
    public RegistrationResult registerCoordinator(RegistrationInput input) {
        return register(input, Role.COORDINATOR);
    }

    RegistrationResult register(RegistrationInput input, Role role) {
        var email = EmailAddresses.normalize(input.email());
        var existing = users.findByEmail(email);
        if (existing.isPresent()) {
            return addRole(existing.get(), input, role);
        }
        return createAccount(input, email, role);
    }

    RegistrationResult addRole(User user, RegistrationInput input, Role role) {
        if (!BcryptUtil.matches(input.password(), user.passwordHash)) {
            throw new InvalidCredentialsException();
        }
        user.roles.add(role);
        user.name = input.name();
        if (input.bio() != null) {
            user.bio = input.bio();
        }
        return new RegistrationResult(user, false);
    }

    RegistrationResult createAccount(RegistrationInput input, String email, Role role) {
        var user = new User();
        user.id = UUID.randomUUID();
        user.name = input.name();
        user.email = email;
        user.passwordHash = BcryptUtil.bcryptHash(input.password());
        user.bio = input.bio();
        user.roles = new HashSet<>(Set.of(role));
        users.persist(user);
        return new RegistrationResult(user, true);
    }
}
