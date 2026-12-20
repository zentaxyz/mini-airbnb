package com.airbnbmini.client.booking;

import com.airbnbmini.client.booking.model.BookingItem;
import com.airbnbmini.client.core.ApiClient;
import com.airbnbmini.client.core.ApiClientException;
import com.fasterxml.jackson.core.type.TypeReference;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BookingApiService {

    private final ApiClient api = ApiClient.getInstance();

    public BookingItem createBooking(Long roomId, LocalDate checkIn, LocalDate checkOut, int numGuests, String note)
            throws ApiClientException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("roomId", roomId);
        body.put("checkIn", checkIn.toString());
        body.put("checkOut", checkOut.toString());
        body.put("numGuests", numGuests);
        if (note != null && !note.isBlank()) {
            body.put("note", note.trim());
        }
        return api.post("/api/bookings", body, BookingItem.class);
    }

    public List<BookingItem> getMyBookings() throws ApiClientException {
        return api.get("/api/bookings/my", new TypeReference<>() {});
    }

    public BookingItem cancelBooking(Long bookingId) throws ApiClientException {
        return api.patch("/api/bookings/" + bookingId + "/cancel", null, BookingItem.class);
    }
}
