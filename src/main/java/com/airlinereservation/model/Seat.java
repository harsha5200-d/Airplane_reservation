package com.airlinereservation.model;

import java.io.Serializable;
import java.util.Objects;

public class Seat implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String seatNumber;
    private final SeatClass seatClass;
    private boolean booked;

    public Seat(String seatNumber, SeatClass seatClass) {
        this.seatNumber = seatNumber;
        this.seatClass = seatClass;
        this.booked = false;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public SeatClass getSeatClass() {
        return seatClass;
    }

    public boolean isBooked() {
        return booked;
    }

    public void setBooked(boolean booked) {
        this.booked = booked;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Seat)) {
            return false;
        }
        Seat seat = (Seat) o;
        return Objects.equals(seatNumber, seat.seatNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(seatNumber);
    }

    @Override
    public String toString() {
        return seatNumber + " [" + seatClass + "] " + (booked ? "BOOKED" : "AVAILABLE");
    }
}
