package com.dearrudam.draft.boundary;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.LinkedHashMap;
import java.util.Map;

interface DraftApi {

    String PASSWORD = "Abc123!@";

    static Response listDrafts(String token) {
        return get("/api/drafts", token);
    }

    static Response createDraft(Map<String, ?> body, String token) {
        return post("/api/drafts", body, token);
    }

    static Response getDraft(long id, String token) {
        return get("/api/drafts/" + id, token);
    }

    static Response updateDraft(long id, Map<String, ?> body, String token) {
        return put("/api/drafts/" + id, body, token);
    }

    static Response deleteDraft(long id, String token) {
        return delete("/api/drafts/" + id, token);
    }

    static Response post(String path, Map<String, ?> body, String token) {
        var request = authorized(given().contentType(ContentType.JSON).body(body), token);
        return request.when().post(path);
    }

    static Response put(String path, Map<String, ?> body, String token) {
        var request = authorized(given().contentType(ContentType.JSON).body(body), token);
        return request.when().put(path);
    }

    static Response get(String path, String token) {
        return authorized(given(), token).when().get(path);
    }

    static Response delete(String path, String token) {
        return authorized(given(), token).when().delete(path);
    }

    static RequestSpecification authorized(RequestSpecification request, String token) {
        if (token == null) {
            return request;
        }
        return request.header("Authorization", bearer(token));
    }

    static long createDraftSucceeding(String token, Map<String, ?> body) {
        var response = createDraft(body, token);
        assertThat(response.statusCode()).isEqualTo(201);
        return response.jsonPath().getLong("id");
    }

    static String speakerToken(String name, String email) {
        registerSpeakerSucceeding(name, email, PASSWORD, null);
        return loginSucceeding(email, PASSWORD);
    }

    static String coordinatorToken(String name, String email) {
        registerCoordinatorSucceeding(name, email, PASSWORD, null);
        return loginSucceeding(email, PASSWORD);
    }

    static long registerSpeakerSucceeding(String name, String email, String password, String bio) {
        var response = post("/api/v1/speakers", registrationBody(name, email, password, bio), null);
        assertThat(response.statusCode()).isIn(200, 201);
        return response.jsonPath().getLong("id");
    }

    static long registerCoordinatorSucceeding(String name, String email, String password, String bio) {
        var response = post("/api/v1/coordinators", registrationBody(name, email, password, bio), null);
        assertThat(response.statusCode()).isIn(200, 201);
        return response.jsonPath().getLong("id");
    }

    static String loginSucceeding(String email, String password) {
        var response = post("/api/v1/auth/login", loginBody(email, password), null);
        assertThat(response.statusCode()).isEqualTo(200);
        return response.jsonPath().getString("access_token");
    }

    static Map<String, Object> draftBody(String title, String abstractText, String level, Integer durationMinutes) {
        var body = new LinkedHashMap<String, Object>();
        if (title != null) {
            body.put("title", title);
        }
        if (abstractText != null) {
            body.put("abstract", abstractText);
        }
        if (level != null) {
            body.put("level", level);
        }
        if (durationMinutes != null) {
            body.put("durationMinutes", durationMinutes);
        }
        return body;
    }

    static Map<String, Object> validDraftBody() {
        return draftBody("Modern Java", "A practical introduction to modern Java.", "BEGINNER", 45);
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

    static String abstractText(Response response) {
        Map<String, Object> body = response.jsonPath().getMap("$");
        return (String) body.get("abstract");
    }

    static String bearer(String token) {
        return "Bearer %s".formatted(token);
    }
}
