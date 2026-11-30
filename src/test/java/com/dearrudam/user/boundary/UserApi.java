package com.dearrudam.user.boundary;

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
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

interface UserApi {

    String ISSUER = "c4p-manager";
    ObjectMapper MAPPER = new ObjectMapper();

    static String registrationJson(String name, String email, String password, String bio) {
        var fields = new LinkedHashMap<String, Object>();
        fields.put("name", name);
        fields.put("email", email);
        fields.put("password", password);
        fields.put("bio", bio);
        return json(fields);
    }

    static String loginJson(String email, String password) {
        var fields = new LinkedHashMap<String, Object>();
        fields.put("email", email);
        fields.put("password", password);
        return json(fields);
    }

    static String profileUpdateJson(String name, String bio) {
        var fields = new LinkedHashMap<String, Object>();
        fields.put("name", name);
        fields.put("bio", bio);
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

    static List<String> textList(JsonNode node, String field) {
        return StreamSupport.stream(node.get(field).spliterator(), false)
                .map(JsonNode::asText)
                .toList();
    }

    static Response postJson(String path, String body) {
        return given().contentType(ContentType.JSON).body(body).when().post(path);
    }

    static Response putJson(String path, String body) {
        return given().contentType(ContentType.JSON).body(body).when().put(path);
    }

    static Response putJson(String path, String body, String token) {
        return given().contentType(ContentType.JSON)
                .header("Authorization", bearer(token))
                .body(body)
                .when()
                .put(path);
    }

    static Response getJson(String path, String token) {
        return getJson(path, Map.of(), token);
    }

    static Response getJson(String path, Map<String, String> queryParams, String token) {
        var request = given().queryParams(queryParams);
        if (token != null) {
            request.header("Authorization", bearer(token));
        }
        return request.when().get(path);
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
