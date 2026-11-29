package com.dearrudam.user.control;

import com.dearrudam.user.entity.Role;
import com.dearrudam.user.entity.User;
import com.dearrudam.user.entity.UserRepository;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Duration;
import java.util.stream.Collectors;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class UserLogin {

    static final String ISSUER = "c4p-manager";
    static final String TOKEN_TYPE = "Bearer";

    @Inject
    UserRepository users;

    @ConfigProperty(name = "jwt.token-ttl-seconds")
    long tokenTtlSeconds;

    @Transactional
    public IssuedToken login(String email, String password) {
        var normalizedEmail = EmailNormalization.normalize(email);
        var user = users.findByEmail(normalizedEmail)
                .filter(account -> PasswordHashing.matches(password, account.passwordHash))
                .orElseThrow(InvalidCredentialsException::new);
        if (PasswordHashing.requiresUpgrade(user.passwordHash)) {
            user.passwordHash = PasswordHashing.hash(password);
        }
        return issueToken(user);
    }

    IssuedToken issueToken(User user) {
        var roles = user.roles.stream()
                .map(Role::name)
                .collect(Collectors.toUnmodifiableSet());
        var token = Jwt.upn(user.email)
                .issuer(ISSUER)
                .groups(roles)
                .expiresIn(Duration.ofSeconds(tokenTtlSeconds))
                .sign();
        return new IssuedToken(token, TOKEN_TYPE, tokenTtlSeconds);
    }

    public record IssuedToken(String token, String tokenType, long expiresIn) {
    }
}
