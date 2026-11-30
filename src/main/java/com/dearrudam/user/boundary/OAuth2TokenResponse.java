package com.dearrudam.user.boundary;

import com.dearrudam.user.control.AccessToken;
import com.fasterxml.jackson.annotation.JsonProperty;

public record OAuth2TokenResponse(
        @JsonProperty("access_token") String accessToken,
        @JsonProperty("token_type") String tokenType,
        @JsonProperty("expires_in") long expiresIn) {

    static OAuth2TokenResponse from(AccessToken accessToken) {
        return new OAuth2TokenResponse(accessToken.token(), "Bearer", accessToken.expiresIn());
    }
}
