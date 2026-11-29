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
import java.util.List;
import java.util.Map;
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
            case R5_1 -> returnsOAuthBearerTokenTypeAndLifetime();
            case R5_2 -> tokenIdentifiesAccountAndCarriesRoles();
            case R5_3 -> rejectsInvalidCredentialsAndUnknownAccounts();
            case R5_4 -> rejectsInvalidInput();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Rn> requirements() {
        return Stream.of(R5_1, R5_2, R5_3, R5_4);
    }

    void returnsOAuthBearerTokenTypeAndLifetime() {
        UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", UserApi.VALID_PASSWORD, null);

        var response = UserApi.login(UserApi.loginBody("alice@example.com", UserApi.VALID_PASSWORD));

        assertThat(response.statusCode()).isEqualTo(200);
        var json = response.jsonPath();
        assertThat(json.getString("access_token")).isNotBlank();
        assertThat(json.getString("token_type")).isEqualTo("Bearer");
        assertThat(json.getLong("expires_in")).isEqualTo(3600);
        assertThat(json.getMap("$").keySet()).containsExactlyInAnyOrder("access_token", "token_type", "expires_in");
        assertThat(response.header("Cache-Control")).isEqualTo("no-store");
        assertThat(response.header("Pragma")).isEqualTo("no-cache");
    }

    void tokenIdentifiesAccountAndCarriesRoles() throws Exception {
        UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", UserApi.VALID_PASSWORD, null);
        UserApi.registerCoordinator(UserApi.registrationBody("Alice", "alice@example.com", UserApi.VALID_PASSWORD, null));

        var response = UserApi.login(UserApi.loginBody("alice@example.com", UserApi.VALID_PASSWORD));
        var token = response.jsonPath().getString("access_token");
        var jwt = jwtParser.parse(token);

        assertThat(jwt.<String>getClaim("upn")).isEqualTo("alice@example.com");
        assertThat(jwt.getIssuer()).isEqualTo("c4p-manager");
        assertThat(jwt.getGroups()).containsExactlyInAnyOrder("SPEAKER", "COORDINATOR");
        assertThat(jwt.getExpirationTime() - jwt.getIssuedAtTime()).isEqualTo(3600);
        assertThat(header(token)).contains("\"alg\":\"RS256\"");
    }

    void rejectsInvalidCredentialsAndUnknownAccounts() {
        var unknown = UserApi.login(UserApi.loginBody("missing@example.com", UserApi.VALID_PASSWORD));
        UserApi.registerSpeakerSucceeding("Alice", "alice@example.com", UserApi.VALID_PASSWORD, null);
        var wrongPassword = UserApi.login(UserApi.loginBody("alice@example.com", UserApi.OTHER_VALID_PASSWORD));

        var maxLengthPassword = "Abc123!@" + "x".repeat(120);
        UserApi.registerSpeakerSucceeding("Max", "max@example.com", maxLengthPassword, null);
        var sameBcryptPrefix = UserApi.login(
                UserApi.loginBody("max@example.com", maxLengthPassword.substring(0, 127) + "y"));

        assertThat(unknown.statusCode()).isEqualTo(401);
        assertThat(unknown.jsonPath().getString("error")).isEqualTo("invalid credentials");
        assertThat(wrongPassword.statusCode()).isEqualTo(401);
        assertThat(wrongPassword.jsonPath().getString("error")).isEqualTo("invalid credentials");
        assertThat(sameBcryptPrefix.statusCode()).isEqualTo(401);
        assertThat(sameBcryptPrefix.jsonPath().getString("error")).isEqualTo("invalid credentials");
    }

    void rejectsInvalidInput() {
        var invalidLogins = List.of(
                invalidLogin(null, UserApi.VALID_PASSWORD, "email"),
                invalidLogin(" ", UserApi.VALID_PASSWORD, "email"),
                invalidLogin("not-an-email", UserApi.VALID_PASSWORD, "email"),
                invalidLogin("a".repeat(250) + "@example.com", UserApi.VALID_PASSWORD, "email"),
                invalidLogin("alice@example.com", null, "password"),
                invalidLogin("alice@example.com", " ", "password"));

        invalidLogins.forEach(invalid -> assertLoginRejected(invalid.body(), invalid.field()));
    }

    InvalidLogin invalidLogin(String email, String password, String field) {
        return new InvalidLogin(UserApi.loginBody(email, password), field);
    }

    void assertLoginRejected(Map<String, Object> body, String field) {
        var response = UserApi.login(body);

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.jsonPath().getString("field")).isEqualTo(field);
        assertThat(response.jsonPath().getString("error")).isNotBlank();
    }

    String header(String token) {
        var encodedHeader = token.split("\\.")[0];
        return new String(Base64.getUrlDecoder().decode(encodedHeader), UTF_8);
    }

    record InvalidLogin(Map<String, Object> body, String field) {
    }
}
