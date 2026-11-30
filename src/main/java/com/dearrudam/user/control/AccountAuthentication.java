package com.dearrudam.user.control;

import com.dearrudam.user.entity.Role;
import com.dearrudam.user.entity.UserRepository;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Duration;
import java.util.stream.Collectors;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class AccountAuthentication {

    @Inject
    UserRepository users;

    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String issuer;

    @ConfigProperty(name = "jwt.token-ttl-seconds")
    long tokenTtlSeconds;

    public AccessToken login(CredentialsInput input) {
        var email = EmailAddresses.normalize(input.email());
        var user = users.findByEmail(email).orElseThrow(InvalidCredentialsException::new);
        if (!BcryptUtil.matches(input.password(), user.passwordHash)) {
            throw new InvalidCredentialsException();
        }
        var roles = user.roles.stream().map(Role::name).collect(Collectors.toSet());
        var token = Jwt.upn(user.email)
                .subject(user.id.toString())
                .groups(roles)
                .issuer(issuer)
                .expiresIn(Duration.ofSeconds(tokenTtlSeconds))
                .sign();
        return new AccessToken(token, tokenTtlSeconds);
    }
}
