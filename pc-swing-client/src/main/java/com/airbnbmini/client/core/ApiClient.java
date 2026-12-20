package com.airbnbmini.client.core;

import com.airbnbmini.client.core.model.ApiErrorDto;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.util.UUID;

/**
 * Lop dung chung goi REST API den /backend-api bang java.net.http.HttpClient (co san trong JDK 17+).
 * Tu dong dinh kem header "Authorization: Bearer <token>" neu da dang nhap.
 */
public final class ApiClient {

    private static final ApiClient INSTANCE = new ApiClient();

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;
    private final Duration timeout;

    private ApiClient() {
        this.baseUrl = AppConfig.getApiBaseUrl();
        this.timeout = Duration.ofSeconds(AppConfig.getTimeoutSeconds());
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(this.timeout)
                .build();
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public static ApiClient getInstance() {
        return INSTANCE;
    }

    /**
     * Ghep baseUrl cho cac duong dan anh tuong doi (VD: /uploads/abc.jpg -> http://localhost:8081/uploads/abc.jpg).
     */
    public String resolveUrl(String url) {
        if (url == null || url.isBlank()) {
            return url;
        }
        String trimmed = url.trim();
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        return baseUrl + (trimmed.startsWith("/") ? trimmed : "/" + trimmed);
    }

    public <T> T get(String path, Class<T> responseType) throws ApiClientException {
        return send("GET", path, null, responseType, null);
    }

    public <T> T get(String path, TypeReference<T> typeRef) throws ApiClientException {
        return send("GET", path, null, null, typeRef);
    }

    public <T> T post(String path, Object body, Class<T> responseType) throws ApiClientException {
        return send("POST", path, body, responseType, null);
    }

    public <T> T put(String path, Object body, Class<T> responseType) throws ApiClientException {
        return send("PUT", path, body, responseType, null);
    }

    public <T> T patch(String path, Object body, Class<T> responseType) throws ApiClientException {
        return send("PATCH", path, body, responseType, null);
    }

    public void delete(String path) throws ApiClientException {
        send("DELETE", path, null, Void.class, null);
    }

    public <T> T postMultipart(String path, String fieldName, File file, Class<T> responseType)
            throws ApiClientException {
        String fullUrl = baseUrl + (path.startsWith("/") ? path : "/" + path);
        String boundary = "----AirbnbMiniBoundary" + UUID.randomUUID().toString().replace("-", "");

        try {
            String contentType = Files.probeContentType(file.toPath());
            if (contentType == null || contentType.isBlank()) {
                contentType = "application/octet-stream";
            }
            byte[] fileBytes = Files.readAllBytes(file.toPath());
            String safeName = file.getName().replace("\"", "");

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            out.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
            out.write(("Content-Disposition: form-data; name=\"" + fieldName + "\"; filename=\"" + safeName + "\"\r\n")
                    .getBytes(StandardCharsets.UTF_8));
            out.write(("Content-Type: " + contentType + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            out.write(fileBytes);
            out.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(fullUrl))
                    .timeout(Duration.ofSeconds(Math.max(30, timeout.toSeconds())))
                    .header("Accept", "application/json; charset=UTF-8")
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(out.toByteArray()));

            String token = SessionManager.getToken();
            if (token != null && !token.isBlank()) {
                builder.header("Authorization", "Bearer " + token);
            }

            HttpResponse<String> response = httpClient.send(
                    builder.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
            );
            int status = response.statusCode();
            String respBody = response.body() != null ? response.body() : "";
            if (status >= 200 && status < 300) {
                return objectMapper.readValue(respBody, responseType);
            }
            throw parseError(status, respBody);
        } catch (ApiClientException e) {
            throw e;
        } catch (ConnectException e) {
            throw new ApiClientException(0, "Không thể kết nối tới Backend (" + baseUrl + ").");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiClientException(0, "Tải ảnh bị gián đoạn.");
        } catch (IOException e) {
            throw new ApiClientException(0, "Lỗi khi đọc hoặc gửi file ảnh: " + e.getMessage());
        }
    }

    private <T> T send(
            String method,
            String path,
            Object body,
            Class<T> responseType,
            TypeReference<T> typeRef
    ) throws ApiClientException {
        String fullUrl = baseUrl + (path.startsWith("/") ? path : "/" + path);

        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(fullUrl))
                    .timeout(timeout)
                    .header("Accept", "application/json; charset=UTF-8");

            String token = SessionManager.getToken();
            if (token != null && !token.isBlank()) {
                builder.header("Authorization", "Bearer " + token);
            }

            if (body != null) {
                String json = objectMapper.writeValueAsString(body);
                builder.header("Content-Type", "application/json; charset=UTF-8");
                builder.method(method, HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8));
            } else {
                builder.method(method, HttpRequest.BodyPublishers.noBody());
            }

            HttpResponse<String> response = httpClient.send(
                    builder.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
            );

            int status = response.statusCode();
            String respBody = response.body() != null ? response.body() : "";

            if (status >= 200 && status < 300) {
                if (responseType == Void.class || respBody.isBlank()) {
                    return null;
                }
                if (typeRef != null) {
                    return objectMapper.readValue(respBody, typeRef);
                }
                return objectMapper.readValue(respBody, responseType);
            }

            throw parseError(status, respBody);
        } catch (ApiClientException e) {
            throw e;
        } catch (ConnectException e) {
            throw new ApiClientException(0,
                    "Không thể kết nối tới Backend (" + baseUrl + ").\nHãy chắc chắn project backend-api đang chạy!");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiClientException(0, "Yêu cầu bị gián đoạn.");
        } catch (IOException e) {
            throw new ApiClientException(0, "Lỗi mạng hoặc đọc dữ liệu: " + e.getMessage());
        }
    }

    private ApiClientException parseError(int status, String respBody) {
        if (respBody != null && !respBody.isBlank()) {
            try {
                ApiErrorDto err = objectMapper.readValue(respBody, ApiErrorDto.class);
                if (err.message() != null && !err.message().isBlank()) {
                    return new ApiClientException(status, err.message(), err.fieldErrors());
                }
            } catch (IOException ignored) {
                // Fallback ben duoi
            }
        }
        return new ApiClientException(status, "Lỗi từ máy chủ (HTTP " + status + ").");
    }
}
