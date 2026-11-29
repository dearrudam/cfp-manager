package com.dearrudam.user.control;

import com.dearrudam.user.entity.Role;
import com.dearrudam.user.entity.User;
import com.dearrudam.user.entity.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;

@ApplicationScoped
public class UserDirectory {

    @Inject
    UserRepository users;

    public List<User> speakers(String callerEmail) {
        return withRole(Role.SPEAKER, callerEmail);
    }

    public List<User> coordinators(String callerEmail) {
        return withRole(Role.COORDINATOR, callerEmail);
    }

    List<User> withRole(Role role, String callerEmail) {
        var matches = users.findByRole(role);
        if (callerEmail == null) {
            return matches;
        }
        var normalizedCallerEmail = EmailNormalization.normalize(callerEmail);
        return matches.stream()
                .filter(user -> !user.email.equals(normalizedCallerEmail))
                .toList();
    }
}
