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

    public User get(String callerEmail) {
        return users.findByEmail(callerEmail).orElseThrow(InvalidCredentialsException::new);
    }

    @Transactional
    public User update(String callerEmail, ProfileUpdateInput input) {
        if (input.name() == null && input.bio() == null) {
            throw new InvalidInputException("request", "at least one non-null mutable field is required");
        }
        var user = get(callerEmail);
        if (input.name() != null) {
            user.name = input.name();
        }
        if (input.bio() != null) {
            user.bio = input.bio();
        }
        return user;
    }
}
