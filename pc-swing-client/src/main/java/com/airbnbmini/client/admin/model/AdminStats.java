package com.airbnbmini.client.admin.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AdminStats(
        long totalUsers,
        long totalHosts,
        long totalGuests,
        long totalRooms,
        long pendingRooms,
        long approvedRooms,
        long totalBookings,
        long pendingBookings,
        long confirmedBookings,
        BigDecimal totalRevenue
) {}
