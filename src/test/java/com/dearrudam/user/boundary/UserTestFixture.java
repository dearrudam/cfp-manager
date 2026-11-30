package com.dearrudam.user.boundary;

import com.dearrudam.user.entity.Role;
import com.dearrudam.user.entity.User;
import com.dearrudam.user.entity.UserRepository;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@ApplicationScoped
public class UserTestFixture {

    static final String PASSWORD = "Abc123!@";
    static final String PASSWORD_HASH = BcryptUtil.bcryptHash(PASSWORD);

    @Inject
    UserRepository users;

    @Transactional
    public void reset() {
        users.deleteAll();
    }

    @Transactional
    public User create(String name, String email, Role... roles) {
        return create(name, email, null, roles);
    }

    @Transactional
    public User create(String name, String email, String bio, Role... roles) {
        var user = new User();
        user.id = UUID.randomUUID();
        user.name = name;
        user.email = email.strip().toLowerCase(Locale.ROOT);
        user.passwordHash = PASSWORD_HASH;
        user.bio = bio;
        user.roles = new HashSet<>(Set.of(roles));
        users.persist(user);
        return user;
    }

    public Optional<User> findByEmail(String email) {
        return users.findByEmail(email.strip().toLowerCase(Locale.ROOT));
    }

    public long count() {
        return users.count();
    }
}
