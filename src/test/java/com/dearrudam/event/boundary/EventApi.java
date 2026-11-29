package com.dearrudam.event.boundary;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.LinkedHashMap;
import java.util.Map;

interface EventApi {

    String VALID_PASSWORD = "Abc123!@";

    static Response createEvent(Map<String, ?> body) {
        return post("/api/events", body);
    }

    static Response createEvent(Map<String, ?> body, String token) {
        return post("/api/events", body, token);
    }

    static Response listEvents() {
        return get("/api/events");
    }

    static Response getEvent(long id) {
        return get("/api/events/" + id);
    }

    static Response post(String path, Map<String, ?> body) {
        return given().contentType(ContentType.JSON).body(body).when().post(path);
    }

    static Response post(String path, Map<String, ?> body, String token) {
        return given().contentType(ContentType.JSON).header("Authorization", bearer(token)).body(body).when().post(path);
    }

    static Response get(String path) {
        return given().when().get(path);
    }

    static long createEventSucceeding(String token, String name, String description, String startAt, String endAt) {
        var response = createEvent(eventBody(name, description, startAt, endAt), token);
        assertThat(response.statusCode()).isEqualTo(201);
        return response.jsonPath().getLong("id");
    }

    static String coordinatorToken(String name, String email, String password) {
        registerCoordinatorSucceeding(name, email, password);
        return loginSucceeding(email, password);
    }

    static String speakerToken(String name, String email, String password) {
        registerSpeakerSucceeding(name, email, password);
        return loginSucceeding(email, password);
    }

    static long registerCoordinatorSucceeding(String name, String email, String password) {
        var response = post("/api/v1/coordinators", registrationBody(name, email, password));
        assertThat(response.statusCode()).isIn(200, 201);
        return response.jsonPath().getLong("id");
    }

    static long registerSpeakerSucceeding(String name, String email, String password) {
        var response = post("/api/v1/speakers", registrationBody(name, email, password));
        assertThat(response.statusCode()).isIn(200, 201);
        return response.jsonPath().getLong("id");
    }

    static String loginSucceeding(String email, String password) {
        var response = post("/api/v1/auth/login", loginBody(email, password));
        assertThat(response.statusCode()).isEqualTo(200);
        return response.jsonPath().getString("access_token");
    }

    static Map<String, Object> eventBody(String name, String description, String startAt, String endAt) {
        var body = new LinkedHashMap<String, Object>();
        if (name != null) {
            body.put("name", name);
        }
        if (description != null) {
            body.put("description", description);
        }
        if (startAt != null) {
            body.put("startAt", startAt);
        }
        if (endAt != null) {
            body.put("endAt", endAt);
        }
        return body;
    }

    static Map<String, Object> registrationBody(String name, String email, String password) {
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

    static String bearer(String token) {
        return "Bearer %s".formatted(token);
    }
}
