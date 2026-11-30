package com.dearrudam.user.boundary;

import com.dearrudam.user.control.UserPage;
import com.dearrudam.user.entity.Role;
import com.dearrudam.user.entity.User;
import java.util.List;

interface UserRepresentationMapper {

    static AccountResponse account(User user) {
        return new AccountResponse(user.id, user.name, user.email, roleNames(user), user.bio);
    }

    static PublicProfileResponse publicProfile(User user) {
        return new PublicProfileResponse(user.id, user.name, roleNames(user), user.bio);
    }

    static UserSummary summary(User user) {
        return new UserSummary(user.id, user.name);
    }

    static UserSummaryPage page(UserPage page) {
        var items = page.items().stream().map(UserRepresentationMapper::summary).toList();
        return new UserSummaryPage(items, page.page(), page.size(), page.totalItems(), page.totalPages());
    }

    static List<String> roleNames(User user) {
        return user.roles.stream().map(Role::name).sorted().toList();
    }
}
