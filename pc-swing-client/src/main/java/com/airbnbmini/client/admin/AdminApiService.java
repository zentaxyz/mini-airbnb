package com.airbnbmini.client.admin;

import com.airbnbmini.client.admin.model.AdminStats;
import com.airbnbmini.client.core.ApiClient;
import com.airbnbmini.client.core.ApiClientException;
import com.airbnbmini.client.core.model.UserInfo;
import com.airbnbmini.client.room.model.RoomItem;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;

public class AdminApiService {

    private final ApiClient api = ApiClient.getInstance();

    public AdminStats getStats() throws ApiClientException {
        return api.get("/api/admin/stats", AdminStats.class);
    }

    public List<UserInfo> listUsers() throws ApiClientException {
        return api.get("/api/admin/users", new TypeReference<>() {});
    }

    public UserInfo toggleUserActive(Long userId) throws ApiClientException {
        return api.patch("/api/admin/users/" + userId + "/toggle-active", null, UserInfo.class);
    }

    public List<RoomItem> listRooms(String status) throws ApiClientException {
        String path = (status != null && !status.isBlank())
                ? "/api/admin/rooms?status=" + status
                : "/api/admin/rooms";
        return api.get(path, new TypeReference<>() {});
    }

    public RoomItem approveRoom(Long roomId) throws ApiClientException {
        return api.patch("/api/admin/rooms/" + roomId + "/approve", null, RoomItem.class);
    }

    public RoomItem rejectRoom(Long roomId) throws ApiClientException {
        return api.patch("/api/admin/rooms/" + roomId + "/reject", null, RoomItem.class);
    }
}
