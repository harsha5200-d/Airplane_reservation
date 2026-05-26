package com.airlinereservation.support;

import com.airlinereservation.model.Flight;
import com.airlinereservation.model.Seat;
import com.airlinereservation.repository.FlightDataAccess;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class InMemoryFlightRepository implements FlightDataAccess {
    private final Map<String, Flight> flights = new HashMap<String, Flight>();

    @Override
    public List<Flight> findAll() {
        return new ArrayList<Flight>(flights.values());
    }

    @Override
    public Flight findById(String flightId) {
        return flights.get(flightId.toUpperCase());
    }

    @Override
    public List<Flight> search(String source, String destination, LocalDate date) {
        return flights.values().stream()
                .filter(flight -> source == null || source.trim().isEmpty()
                        || flight.getSource().equalsIgnoreCase(source.trim()))
                .filter(flight -> destination == null || destination.trim().isEmpty()
                        || flight.getDestination().equalsIgnoreCase(destination.trim()))
                .filter(flight -> date == null || flight.getDepartureDate().equals(date))
                .collect(Collectors.toList());
    }

    @Override
    public void save(Flight flight) {
        flights.put(flight.getFlightId().toUpperCase(), flight);
    }

    @Override
    public boolean existsById(String flightId) {
        return flights.containsKey(flightId.toUpperCase());
    }

    @Override
    public int countAll() {
        return flights.size();
    }

    @Override
    public boolean isSeatAvailable(String flightId, String seatNumber) {
        Flight flight = findById(flightId);
        if (flight == null) {
            return false;
        }
        Seat seat = flight.findSeat(seatNumber);
        return seat != null && !seat.isBooked();
    }

    @Override
    public void updateSeatBooked(String flightId, String seatNumber, boolean booked) {
        Flight flight = findById(flightId);
        if (flight != null) {
            Seat seat = flight.findSeat(seatNumber);
            if (seat != null) {
                seat.setBooked(booked);
            }
        }
    }

    @Override
    public void updateSeatBooked(Connection connection, String flightId, String seatNumber, boolean booked) {
        updateSeatBooked(flightId, seatNumber, booked);
    }
}
