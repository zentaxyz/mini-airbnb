package com.airbnbmini.client.core;

import java.util.Map;

public class ApiClientException extends Exception {

    private final int status;
    private final Map<String, String> fieldErrors;

    public ApiClientException(int status, String message) {
        this(status, message, null);
    }

    public ApiClientException(int status, String message, Map<String, String> fieldErrors) {
        super(message);
        this.status = status;
        this.fieldErrors = fieldErrors;
    }

    public int getStatus() {
        return status;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
