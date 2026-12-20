package com.airbnbmini.client.core;

import com.airbnbmini.client.core.model.UserInfo;

/**
 * Luu phien dang nhap hien tai (JWT token + thong tin user) trong RAM cua app PC.
 */
public final class SessionManager {

    private static String token;
    private static UserInfo currentUser;

    private SessionManager() {}

    public static void setSession(String jwtToken, UserInfo user) {
        token = jwtToken;
        currentUser = user;
    }

    public static String getToken() {
        return token;
    }

    public static UserInfo getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return token != null && !token.isBlank() && currentUser != null;
    }

    public static boolean hasRole(String role) {
        return isLoggedIn() && role != null && role.equalsIgnoreCase(currentUser.role());
    }

    public static void clear() {
        token = null;
        currentUser = null;
    }
}
