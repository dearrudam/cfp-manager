package com.dearrudam.user.boundary;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.LinkedHashMap;
import java.util.Map;

interface UserApi {

    static Response registerSpeaker(Map<String, ?> body) {
        return post("/api/speakers", body);
    }

    static Response registerCoordinator(Map<String, ?> body) {
        return post("/api/coordinators", body);
    }

    static Response login(Map<String, ?> body) {
        return post("/api/auth/login", body);
    }

    static Response post(String path, Map<String, ?> body) {
        return given().contentType(ContentType.JSON).body(body).when().post(path);
    }

    static Response put(String path, Map<String, ?> body) {
        return given().contentType(ContentType.JSON).body(body).when().put(path);
    }

    static Response put(String path, Map<String, ?> body, String token) {
        return given().contentType(ContentType.JSON).header("Authorization", bearer(token)).body(body).when().put(path);
    }

    static Response get(String path) {
        return given().when().get(path);
    }

    static Response get(String path, String token) {
        return given().header("Authorization", bearer(token)).when().get(path);
    }

    static long registerSpeakerSucceeding(String name, String email, String password, String bio) {
        var response = registerSpeaker(registrationBody(name, email, password, bio));
        assertThat(response.statusCode()).isIn(200, 201);
        return response.jsonPath().getLong("id");
    }

    static long registerCoordinatorSucceeding(String name, String email, String password, String bio) {
        var response = registerCoordinator(registrationBody(name, email, password, bio));
        assertThat(response.statusCode()).isIn(200, 201);
        return response.jsonPath().getLong("id");
    }

    static String loginSucceeding(String email, String password) {
        var response = login(loginBody(email, password));
        assertThat(response.statusCode()).isEqualTo(200);
        return response.jsonPath().getString("token");
    }

    static Map<String, Object> registrationBody(String name, String email, String password, String bio) {
        var body = new LinkedHashMap<String, Object>();
        if (name != null) {
            body.put("name", name);
        }
        if (email != null) {
            body.put("email", email);
        }
        if (password != null) {
            body.put("password", password);
        }
        if (bio != null) {
            body.put("bio", bio);
        }
        return body;
    }

    static Map<String, Object> loginBody(String email, String password) {
        var body = new LinkedHashMap<String, Object>();
        if (email != null) {
            body.put("email", email);
        }
        if (password != null) {
            body.put("password", password);
        }
        return body;
    }

    static Map<String, Object> profileUpdateBody(String name, String bio) {
        var body = new LinkedHashMap<String, Object>();
        if (name != null) {
            body.put("name", name);
        }
        if (bio != null) {
            body.put("bio", bio);
        }
        return body;
    }

    static String bearer(String token) {
        return "Bearer %s".formatted(token);
    }
}
