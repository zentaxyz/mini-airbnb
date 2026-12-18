package com.airbnbmini.admin;

import java.math.BigDecimal;

public record AdminStatsResponse(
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
