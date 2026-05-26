package com.airlinereservation.model;

public enum SeatClass {
    ECONOMY(1.0),
    PREMIUM_ECONOMY(1.4),
    BUSINESS(2.2);

    private final double priceMultiplier;

    SeatClass(double priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }
}
