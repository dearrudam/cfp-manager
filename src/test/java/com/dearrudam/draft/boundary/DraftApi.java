package com.dearrudam.draft.boundary;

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
import java.util.Map;
import java.util.stream.Collectors;

interface DraftApi {

    String ISSUER = "c4p-manager";
    ObjectMapper MAPPER = new ObjectMapper();

    static String draftJson(Object title, Object abstractText, Object level, Object durationMinutes) {
        var fields = new LinkedHashMap<String, Object>();
        fields.put("title", title);
        fields.put("abstract", abstractText);
        fields.put("level", level);
        fields.put("durationMinutes", durationMinutes);
        return json(fields);
    }

    static String updateJson(String field, Object value) {
        var fields = new LinkedHashMap<String, Object>();
        fields.put(field, value);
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

    static Response getJson(String path, Map<String, String> queryParams, String token) {
        var request = given().queryParams(queryParams);
        if (token != null) {
            request.header("Authorization", bearer(token));
        }
        return request.when().get(path);
    }

    static Response deleteJson(String path, String token) {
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
