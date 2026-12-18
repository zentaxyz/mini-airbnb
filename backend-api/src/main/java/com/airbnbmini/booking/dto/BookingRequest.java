package com.airbnbmini.booking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record BookingRequest(
        @NotNull(message = "Vui lòng chọn phòng.")
        Long roomId,

        @NotNull(message = "Ngày nhận phòng không được để trống.")
        LocalDate checkIn,

        @NotNull(message = "Ngày trả phòng không được để trống.")
        LocalDate checkOut,

        @Min(value = 1, message = "Số khách ít nhất là 1.")
        int numGuests,

        @Size(max = 500, message = "Ghi chú tối đa 500 ký tự.")
        String note
) {}
