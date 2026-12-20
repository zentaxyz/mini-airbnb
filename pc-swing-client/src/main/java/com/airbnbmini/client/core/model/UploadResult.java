package com.airbnbmini.client.core.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UploadResult(
        String url,
        String fileName,
        long size
) {}
