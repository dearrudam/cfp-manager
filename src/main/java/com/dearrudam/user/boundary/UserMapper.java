package com.dearrudam.user.boundary;

import com.dearrudam.user.control.UserLogin.IssuedToken;
import com.dearrudam.user.entity.Role;
import com.dearrudam.user.entity.User;
import java.util.List;

interface UserMapper {

    static AccountResponse account(User user) {
        return new AccountResponse(user.id, user.name, user.email, roles(user), user.bio, user.createdAt);
    }

    static UserSummaryResponse summary(User user) {
        return new UserSummaryResponse(user.id, user.name);
    }

    static PublicProfileResponse publicProfile(User user) {
        return new PublicProfileResponse(user.id, user.name, roles(user), user.bio);
    }

    static LoginResponse login(IssuedToken token) {
        return new LoginResponse(token.token(), token.tokenType(), token.expiresIn());
    }

    static List<Role> roles(User user) {
        return user.roles.stream().sorted().toList();
    }
}
