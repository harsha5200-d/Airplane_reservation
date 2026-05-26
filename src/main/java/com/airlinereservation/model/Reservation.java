package com.airlinereservation.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status {
        CONFIRMED, CANCELLED
    }

    private final String bookingId;
    private final Flight flight;
    private final Passenger passenger;
    private final Seat seat;
    private final double totalAmount;
    private final LocalDateTime bookedAt;
    private Status status;

    public Reservation(String bookingId, Flight flight, Passenger passenger, Seat seat,
                       double totalAmount, LocalDateTime bookedAt) {
        this.bookingId = bookingId;
        this.flight = flight;
        this.passenger = passenger;
        this.seat = seat;
        this.totalAmount = totalAmount;
        this.bookedAt = bookedAt;
        this.status = Status.CONFIRMED;
    }

    public String getBookingId() {
        return bookingId;
    }

    public Flight getFlight() {
        return flight;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public Seat getSeat() {
        return seat;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Reservation)) {
            return false;
        }
        Reservation reservation = (Reservation) o;
        return Objects.equals(bookingId, reservation.bookingId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookingId);
    }

    @Override
    public String toString() {
        return String.format(
                "Booking: %s | %s | %s -> %s | Seat %s | Rs.%.2f | %s | %s",
                bookingId,
                passenger.getFullName(),
                flight.getSource(),
                flight.getDestination(),
                seat.getSeatNumber(),
                totalAmount,
                status,
                bookedAt
        );
    }
}
