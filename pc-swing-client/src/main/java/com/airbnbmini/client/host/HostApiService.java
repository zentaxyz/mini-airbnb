package com.airbnbmini.client.host;

import com.airbnbmini.client.booking.model.BookingItem;
import com.airbnbmini.client.core.ApiClient;
import com.airbnbmini.client.core.ApiClientException;
import com.airbnbmini.client.room.model.RoomFormPayload;
import com.airbnbmini.client.room.model.RoomItem;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;

public class HostApiService {

    private final ApiClient api = ApiClient.getInstance();

    public List<RoomItem> getMyRooms() throws ApiClientException {
        return api.get("/api/host/rooms", new TypeReference<>() {});
    }

    public RoomItem createRoom(RoomFormPayload payload) throws ApiClientException {
        return api.post("/api/host/rooms", payload, RoomItem.class);
    }

    public RoomItem updateRoom(Long roomId, RoomFormPayload payload) throws ApiClientException {
        return api.put("/api/host/rooms/" + roomId, payload, RoomItem.class);
    }

    public RoomItem toggleVisibility(Long roomId) throws ApiClientException {
        return api.patch("/api/host/rooms/" + roomId + "/visibility", null, RoomItem.class);
    }

    public List<BookingItem> getIncomingBookings() throws ApiClientException {
        return api.get("/api/host/bookings", new TypeReference<>() {});
    }

    public BookingItem confirmBooking(Long bookingId) throws ApiClientException {
        return api.patch("/api/host/bookings/" + bookingId + "/confirm", null, BookingItem.class);
    }

    public BookingItem rejectBooking(Long bookingId) throws ApiClientException {
        return api.patch("/api/host/bookings/" + bookingId + "/reject", null, BookingItem.class);
    }
}
