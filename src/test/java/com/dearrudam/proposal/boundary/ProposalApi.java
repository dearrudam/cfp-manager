package com.dearrudam.proposal.boundary;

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
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

interface ProposalApi {

    String PROPOSALS = "/api/v1/proposals";
    String MINE = PROPOSALS + "/mine";
    String ISSUER = "c4p-manager";
    ObjectMapper MAPPER = new ObjectMapper();

    static String proposalPath(UUID id) {
        return PROPOSALS + "/" + id;
    }

    static String speakersPath(UUID id) {
        return proposalPath(id) + "/speakers";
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

    static Response get(String path) {
        return get(path, null, Map.of());
    }

    static Response get(String path, String token) {
        return get(path, token, Map.of());
    }

    static Response get(String path, String token, Map<String, String> query) {
        var request = given().queryParams(query);
        if (token != null) {
            request.header("Authorization", bearer(token));
        }
        return request.when().get(path);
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

    static Response putJson(String path, String body) {
        return putJson(path, body, null);
    }

    static Response putJson(String path, String body, String token) {
        var request = given().contentType(ContentType.JSON).body(body);
        if (token != null) {
            request.header("Authorization", bearer(token));
        }
        return request.when().put(path);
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
