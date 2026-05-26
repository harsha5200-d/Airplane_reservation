package com.airlinereservation.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Flight implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String flightId;
    private final String airline;
    private final String source;
    private final String destination;
    private final LocalDate departureDate;
    private final LocalTime departureTime;
    private final double baseFare;
    private final List<Seat> seats;

    public Flight(String flightId, String airline, String source, String destination,
                  LocalDate departureDate, LocalTime departureTime, double baseFare, List<Seat> seats) {
        this.flightId = flightId;
        this.airline = airline;
        this.source = source;
        this.destination = destination;
        this.departureDate = departureDate;
        this.departureTime = departureTime;
        this.baseFare = baseFare;
        this.seats = new ArrayList<>(seats);
    }

    public String getFlightId() {
        return flightId;
    }

    public String getAirline() {
        return airline;
    }

    public String getSource() {
        return source;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDate getDepartureDate() {
        return departureDate;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public double getBaseFare() {
        return baseFare;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    public List<Seat> getAvailableSeats() {
        return seats.stream().filter(seat -> !seat.isBooked()).collect(Collectors.toList());
    }

    public int getAvailableSeatCount() {
        return (int) seats.stream().filter(seat -> !seat.isBooked()).count();
    }

    public Seat findSeat(String seatNumber) {
        return seats.stream()
                .filter(seat -> seat.getSeatNumber().equalsIgnoreCase(seatNumber))
                .findFirst()
                .orElse(null);
    }

    public double calculateFare(SeatClass seatClass) {
        return baseFare * seatClass.getPriceMultiplier();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Flight)) {
            return false;
        }
        Flight flight = (Flight) o;
        return Objects.equals(flightId, flight.flightId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(flightId);
    }

    @Override
    public String toString() {
        return String.format("%s | %s %s -> %s | %s %s | Seats: %d/%d | Base: Rs.%.0f",
                flightId, airline, source, destination, departureDate, departureTime,
                getAvailableSeatCount(), seats.size(), baseFare);
    }
}
