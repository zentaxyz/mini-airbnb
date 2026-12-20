package com.airbnbmini.client.core.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AuthResult(
        String token,
        String tokenType,
        long expiresInMs,
        UserInfo user
) {}
