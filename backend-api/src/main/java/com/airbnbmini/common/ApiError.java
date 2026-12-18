package com.airbnbmini.common;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Dinh dang loi JSON thong nhat cho ca PC Swing va Android de doc.
 */
public record ApiError(
        int status,
        String message,
        Map<String, String> fieldErrors,
        LocalDateTime timestamp
) {
    public static ApiError of(int status, String message) {
        return new ApiError(status, message, null, LocalDateTime.now());
    }

    public static ApiError ofValidation(int status, String message, Map<String, String> fieldErrors) {
        return new ApiError(status, message, fieldErrors, LocalDateTime.now());
    }
}
