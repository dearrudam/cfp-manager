package com.dearrudam.user.control;

import com.dearrudam.user.entity.User;
import com.dearrudam.user.entity.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class OwnProfile {

    @Inject
    UserRepository users;

    public User profile(String email) {
        return account(email);
    }

    @Transactional
    public User update(String email, String name, String bio) {
        var user = account(email);
        if (name != null) {
            user.name = name;
        }
        if (bio != null) {
            user.bio = bio;
        }
        return user;
    }

    User account(String email) {
        var normalizedEmail = EmailNormalization.normalize(email);
        return users.findByEmail(normalizedEmail)
                .orElseThrow(UnknownAccountException::new);
    }
}
