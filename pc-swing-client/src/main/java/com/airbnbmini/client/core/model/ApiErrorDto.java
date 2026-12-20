package com.airbnbmini.client.core.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiErrorDto(
        int status,
        String message,
        Map<String, String> fieldErrors
) {}
