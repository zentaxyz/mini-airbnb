package com.airbnbmini.common;

import org.springframework.http.HttpStatus;

/**
 * Exception nghiep vu kem HTTP status de GlobalExceptionHandler tra JSON gon gang.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
