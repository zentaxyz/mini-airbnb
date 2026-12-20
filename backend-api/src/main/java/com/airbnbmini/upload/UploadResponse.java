package com.airbnbmini.upload;

public record UploadResponse(
        String url,
        String fileName,
        long size
) {}
