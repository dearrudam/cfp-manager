package com.dearrudam.user.control;

import com.dearrudam.user.entity.User;
import com.dearrudam.user.entity.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.UUID;

@ApplicationScoped
public class PublicProfile {

    @Inject
    UserRepository users;

    public User byId(UUID id) {
        return users.findByIdOptional(id).orElseThrow(UserNotFoundException::new);
    }
}
