package com.dearrudam.cfp.boundary;

import static io.restassured.RestAssured.given;

import com.dearrudam.user.entity.Role;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.smallrye.jwt.build.Jwt;
import java.time.Duration;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.UUID;
import java.util.stream.Collectors;

interface CfpApi {

    String ISSUER = "c4p-manager";
    ObjectMapper MAPPER = new ObjectMapper();

    static String cfpPath(UUID eventId) {
        return "/api/v1/events/" + eventId + "/cfp";
    }

    static String openPath(UUID eventId) {
        return cfpPath(eventId) + "/open";
    }

    static String closePath(UUID eventId) {
        return cfpPath(eventId) + "/close";
    }

    static String committeePath(UUID eventId) {
        return cfpPath(eventId) + "/committee";
    }

    static String committeeMemberPath(UUID eventId, UUID userId) {
        return committeePath(eventId) + "/" + userId;
    }

    static String committeeMemberJson(Object userId) {
        var fields = new LinkedHashMap<String, Object>();
        fields.put("userId", userId);
        return json(fields);
    }

    static String deadlineJson(Object submissionDeadline) {
        var fields = new LinkedHashMap<String, Object>();
        fields.put("submissionDeadline", submissionDeadline);
        return json(fields);
    }

    static String json(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(exception);
        }
    }

    static JsonNode jsonTree(Response response) {
        try {
            return MAPPER.readTree(response.asString());
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(exception);
        }
    }

    static Response post(String path) {
        return post(path, null);
    }

    static Response post(String path, String token) {
        var request = given();
        if (token != null) {
            request.header("Authorization", bearer(token));
        }
        return request.when().post(path);
    }

    static Response postJson(String path, String body) {
        return postJson(path, body, null);
    }

    static Response postJson(String path, String body, String token) {
        var request = given().contentType(ContentType.JSON).body(body);
        if (token != null) {
            request.header("Authorization", bearer(token));
        }
        return request.when().post(path);
    }

    static Response putJson(String path, String body, String token) {
        var request = given().contentType(ContentType.JSON).body(body);
        if (token != null) {
            request.header("Authorization", bearer(token));
        }
        return request.when().put(path);
    }

    static Response put(String path, String token) {
        var request = given();
        if (token != null) {
            request.header("Authorization", bearer(token));
        }
        return request.when().put(path);
    }

    static Response get(String path) {
        return get(path, null);
    }

    static Response get(String path, String token) {
        var request = given();
        if (token != null) {
            request.header("Authorization", bearer(token));
        }
        return request.when().get(path);
    }

    static Response delete(String path) {
        return delete(path, null);
    }

    static Response delete(String path, String token) {
        var request = given();
        if (token != null) {
            request.header("Authorization", bearer(token));
        }
        return request.when().delete(path);
    }

    static String bearer(String token) {
        return "Bearer " + token;
    }

    static String tokenFor(String email, Role... roles) {
        var groups = Arrays.stream(roles).map(Role::name).collect(Collectors.toSet());
        return Jwt.upn(email)
                .groups(groups)
                .issuer(ISSUER)
                .expiresIn(Duration.ofHours(1))
                .sign();
    }
}
