package com.dearrudam.user.control;

import com.dearrudam.user.entity.User;
import com.dearrudam.user.entity.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Optional;

@ApplicationScoped
public class PublicProfile {

    @Inject
    UserRepository users;

    public User byId(long id) {
        return Optional.ofNullable(users.findById(id))
                .orElseThrow(UserNotFoundException::new);
    }
}
