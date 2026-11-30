package com.dearrudam.user.boundary;

import static com.dearrudam.user.UserRequirement.Rn.R5_1;
import static com.dearrudam.user.UserRequirement.Rn.R5_2;
import static com.dearrudam.user.UserRequirement.Rn.R5_3;
import static com.dearrudam.user.UserRequirement.Rn.R5_4;
import static com.dearrudam.user.boundary.UserApi.jsonTree;
import static com.dearrudam.user.boundary.UserApi.loginJson;
import static com.dearrudam.user.boundary.UserApi.postJson;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.dearrudam.user.UserRequirement.Rn;
import com.dearrudam.user.entity.Role;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import io.smallrye.jwt.auth.principal.JWTParser;
import jakarta.inject.Inject;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
class LoginTest {

    static final String LOGIN = "/api/v1/auth/login";

    @Inject
    UserTestFixture fixture;

    @Inject
    JWTParser jwtParser;

    @BeforeEach
    void reset() {
        fixture.reset();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("requirements")
    void login(Rn requirement) throws Exception {
        switch (requirement) {
            case R5_1 -> returnsOAuth2TokenResponse();
            case R5_2 -> issuedTokenIdentifiesAccountAndRoles();
            case R5_3 -> rejectsInvalidCredentials();
            case R5_4 -> rejectsInvalidLoginInput();
            default -> throw new IllegalArgumentException("Unexpected requirement: " + requirement);
        }
    }

    static Stream<Arguments> requirements() {
        return Stream.of(arguments(R5_1), arguments(R5_2), arguments(R5_3), arguments(R5_4));
    }

    void returnsOAuth2TokenResponse() {
        fixture.create("Login User", "login@example.com", Role.SPEAKER);

        var response = postJson(LOGIN, loginJson("login@example.com", UserTestFixture.PASSWORD));

        assertThat(response.statusCode()).isEqualTo(200);
        var body = jsonTree(response);
        assertThat(body.get("access_token").asText()).isNotBlank();
        assertThat(body.get("token_type").asText()).isEqualTo("Bearer");
        assertThat(body.get("expires_in").asLong()).isEqualTo(3600);
        assertThat(body.has("refresh_token")).isFalse();
        assertThat(body.has("scope")).isFalse();
        assertThat(response.header("Cache-Control")).isEqualTo("no-store");
        assertThat(response.header("Pragma")).isEqualTo("no-cache");
    }

    void issuedTokenIdentifiesAccountAndRoles() throws Exception {
        var user = fixture.create("Token User", "token@example.com", Role.SPEAKER, Role.COORDINATOR);
        var accessToken = loginToken("token@example.com", UserTestFixture.PASSWORD);

        var token = jwtParser.parse(accessToken);

        assertThat(token.getName()).isEqualTo("token@example.com");
        assertThat(token.getSubject()).isEqualTo(user.id.toString());
        assertThat(token.getGroups()).containsExactlyInAnyOrder("SPEAKER", "COORDINATOR");
    }

    void rejectsInvalidCredentials() {
        fixture.create("Credential User", "credentials@example.com", Role.SPEAKER);

        var wrongPassword = postJson(LOGIN, loginJson("credentials@example.com", "wrong-password"));
        var unknownAccount = postJson(LOGIN, loginJson("missing@example.com", UserTestFixture.PASSWORD));

        for (var response : List.of(wrongPassword, unknownAccount)) {
            assertThat(response.statusCode()).isEqualTo(401);
            assertThat(jsonTree(response).get("error").asText()).isNotBlank();
        }
    }

    void rejectsInvalidLoginInput() {
        record InvalidInput(String email, String password, String expectedField) {
        }
        var longEmail = "a".repeat(244) + "@example.com";
        var cases = List.of(
                new InvalidInput(null, "password", "email"),
                new InvalidInput(" ", "password", "email"),
                new InvalidInput("not-an-email", "password", "email"),
                new InvalidInput(longEmail, "password", "email"),
                new InvalidInput("valid@example.com", null, "password"),
                new InvalidInput("valid@example.com", " ", "password"));

        for (var invalid : cases) {
            var response = postJson(LOGIN, loginJson(invalid.email(), invalid.password()));

            assertThat(response.statusCode()).isEqualTo(400);
            var body = jsonTree(response);
            assertThat(body.get("error").asText()).isNotBlank();
            assertThat(body.get("field").asText()).isEqualTo(invalid.expectedField());
        }
    }

    String loginToken(String email, String password) {
        var response = postJson(LOGIN, loginJson(email, password));
        assertThat(response.statusCode()).isEqualTo(200);
        return jsonTree(response).get("access_token").asText();
    }
}
