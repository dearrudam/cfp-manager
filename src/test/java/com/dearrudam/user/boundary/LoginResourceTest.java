package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R5_1;
import static com.dearrudam.user.UserRequirement.Rn.R5_2;
import static com.dearrudam.user.UserRequirement.Rn.R5_3;
import static com.dearrudam.user.UserRequirement.Rn.R5_4;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import com.dearrudam.user.UserRequirement.Rn;
import io.quarkus.test.junit.QuarkusTest;
import io.smallrye.jwt.auth.principal.JWTParser;
import jakarta.inject.Inject;
import java.util.Base64;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class LoginResourceTest {

    @Inject
    DatabaseCleaner database;

    @Inject
    JWTParser jwtParser;

    @BeforeEach
    void cleanDatabase() {
        database.clean();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void login(Rn requirement) throws Exception {
        switch (requirement) {
            case R5_1 -> returnsBearerTokenTypeAndLifetime();
            case R5_2 -> tokenIdentifiesAccountAndCarriesRoles();
            case R5_3 -> rejectsInvalidCredentialsAndUnknownAccounts();
            case R5_4 -> rejectsInvalidInput();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R5_1, R5_2, R5_3, R5_4);
    }

    void returnsBearerTokenTypeAndLifetime() {
        UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", "secret", null);

        var response = UserApi.login(UserApi.loginBody("alice@example.com", "secret"));

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.jsonPath().getString("token")).isNotBlank();
        assertThat(response.jsonPath().getString("tokenType")).isEqualTo("Bearer");
        assertThat(response.jsonPath().getLong("expiresIn")).isEqualTo(3600);
    }

    void tokenIdentifiesAccountAndCarriesRoles() throws Exception {
        UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", "secret", null);
        UserApi.registerCoordinator(UserApi.registrationBody("Alice", "alice@example.com", "secret", null));

        var response = UserApi.login(UserApi.loginBody("alice@example.com", "secret"));
        var token = response.jsonPath().getString("token");
        var jwt = jwtParser.parse(token);

        assertThat(jwt.<String>getClaim("upn")).isEqualTo("alice@example.com");
        assertThat(jwt.getIssuer()).isEqualTo("c4p-manager");
        assertThat(jwt.getGroups()).containsExactlyInAnyOrder("SPEAKER", "COORDINATOR");
        assertThat(jwt.getExpirationTime() - jwt.getIssuedAtTime()).isEqualTo(3600);
        assertThat(header(token)).contains("\"alg\":\"RS256\"");
    }

    void rejectsInvalidCredentialsAndUnknownAccounts() {
        var unknown = UserApi.login(UserApi.loginBody("missing@example.com", "secret"));
        UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", "correct-secret", null);
        var wrongPassword = UserApi.login(UserApi.loginBody("alice@example.com", "wrong-secret"));

        assertThat(unknown.statusCode()).isEqualTo(401);
        assertThat(unknown.jsonPath().getString("error")).isEqualTo("invalid credentials");
        assertThat(wrongPassword.statusCode()).isEqualTo(401);
        assertThat(wrongPassword.jsonPath().getString("error")).isEqualTo("invalid credentials");
    }

    void rejectsInvalidInput() {
        var response = UserApi.login(UserApi.loginBody("alice@example.com", " "));

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("field")).isEqualTo("password");
        assertThat(response.jsonPath().getString("error")).isNotBlank();
    }

    String header(String token) {
        var encodedHeader = token.split("\\.")[0];
        return new String(Base64.getUrlDecoder().decode(encodedHeader), UTF_8);
    }
}
