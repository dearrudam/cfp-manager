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

    public UserPage speakers(String callerEmail, int page, int size) {
        return pageByRole(Role.SPEAKER, callerEmail, page, size);
    }

    public UserPage coordinators(String callerEmail, int page, int size) {
        return pageByRole(Role.COORDINATOR, callerEmail, page, size);
    }

    UserPage pageByRole(Role role, String callerEmail, int page, int size) {
        var totalItems = users.countByRole(role, callerEmail);
        var totalPages = totalItems == 0 ? 0 : (totalItems + size - 1) / size;
        List<User> items = List.of();
        if (totalPages > 0 && page <= totalPages) {
            items = users.pageByRole(role, callerEmail, page - 1, size);
        }
        return new UserPage(items, page, size, totalItems, totalPages);
    }
}
