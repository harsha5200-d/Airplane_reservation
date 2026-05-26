package com.airlinereservation.model;

public class BookingStats {
    private final int totalBookings;
    private final int confirmedBookings;
    private final int cancelledBookings;
    private final double totalRevenue;

    public BookingStats(int totalBookings, int confirmedBookings, int cancelledBookings, double totalRevenue) {
        this.totalBookings = totalBookings;
        this.confirmedBookings = confirmedBookings;
        this.cancelledBookings = cancelledBookings;
        this.totalRevenue = totalRevenue;
    }

    public int getTotalBookings() {
        return totalBookings;
    }

    public int getConfirmedBookings() {
        return confirmedBookings;
    }

    public int getCancelledBookings() {
        return cancelledBookings;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }
}
