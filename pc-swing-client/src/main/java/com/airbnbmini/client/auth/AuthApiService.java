package com.airbnbmini.client.auth;

import com.airbnbmini.client.core.ApiClient;
import com.airbnbmini.client.core.ApiClientException;
import com.airbnbmini.client.core.model.AuthResult;
import com.airbnbmini.client.core.model.UserInfo;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Goi cac endpoint /api/auth/* cua backend-api.
 */
public class AuthApiService {

    private final ApiClient api = ApiClient.getInstance();

    public AuthResult login(String email, String password) throws ApiClientException {
        Map<String, String> body = Map.of(
                "email", email,
                "password", password
        );
        return api.post("/api/auth/login", body, AuthResult.class);
    }

    public AuthResult register(String fullName, String email, String phone, String password, String role)
            throws ApiClientException {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("fullName", fullName);
        body.put("email", email);
        body.put("phone", phone);
        body.put("password", password);
        body.put("role", role);
        return api.post("/api/auth/register", body, AuthResult.class);
    }

    public UserInfo getCurrentUser() throws ApiClientException {
        return api.get("/api/auth/me", UserInfo.class);
    }

    public UserInfo updateAvatar(String avatarUrl) throws ApiClientException {
        return api.patch("/api/auth/avatar", Map.of("avatarUrl", avatarUrl), UserInfo.class);
    }
}
