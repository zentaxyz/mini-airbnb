package com.airbnbmini.client.room;

import com.airbnbmini.client.core.ApiClient;
import com.airbnbmini.client.core.ApiClientException;
import com.airbnbmini.client.room.model.RoomDetail;
import com.airbnbmini.client.room.model.RoomItem;
import com.fasterxml.jackson.core.type.TypeReference;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class RoomApiService {

    private final ApiClient api = ApiClient.getInstance();

    public List<RoomItem> searchRooms(
            String city,
            String keyword,
            String roomType,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Integer guests
    ) throws ApiClientException {
        List<String> params = new ArrayList<>();
        addParam(params, "city", city);
        addParam(params, "keyword", keyword);
        addParam(params, "roomType", roomType);
        if (minPrice != null) params.add("minPrice=" + minPrice.toPlainString());
        if (maxPrice != null) params.add("maxPrice=" + maxPrice.toPlainString());
        if (guests != null && guests > 0) params.add("guests=" + guests);

        String path = "/api/rooms" + (params.isEmpty() ? "" : "?" + String.join("&", params));
        return api.get(path, new TypeReference<>() {});
    }

    public List<String> getCities() throws ApiClientException {
        return api.get("/api/rooms/cities", new TypeReference<>() {});
    }

    public RoomDetail getRoomDetail(Long roomId) throws ApiClientException {
        return api.get("/api/rooms/" + roomId, RoomDetail.class);
    }

    private void addParam(List<String> params, String key, String value) {
        if (value != null && !value.isBlank()) {
            params.add(key + "=" + URLEncoder.encode(value.trim(), StandardCharsets.UTF_8));
        }
    }
}
