package com.airbnbmini.client.core;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Doc cau hinh tu src/main/resources/config.properties (khong hardcode URL API).
 */
public final class AppConfig {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = AppConfig.class.getResourceAsStream("/config.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException ignored) {
            // Dung gia tri mac dinh ben duoi
        }
    }

    private AppConfig() {}

    public static String getApiBaseUrl() {
        String url = PROPS.getProperty("api.base-url", "http://localhost:8081").trim();
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static int getTimeoutSeconds() {
        try {
            return Integer.parseInt(PROPS.getProperty("api.timeout-seconds", "15").trim());
        } catch (NumberFormatException e) {
            return 15;
        }
    }
}
