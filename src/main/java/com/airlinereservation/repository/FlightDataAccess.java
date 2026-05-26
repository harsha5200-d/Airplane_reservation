package com.airlinereservation.repository;

import com.airlinereservation.model.Flight;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

public interface FlightDataAccess {
    List<Flight> findAll();

    Flight findById(String flightId);

    List<Flight> search(String source, String destination, LocalDate date);

    void save(Flight flight);

    boolean existsById(String flightId);

    int countAll();

    boolean isSeatAvailable(String flightId, String seatNumber);

    void updateSeatBooked(String flightId, String seatNumber, boolean booked);

    void updateSeatBooked(Connection connection, String flightId, String seatNumber, boolean booked)
            throws java.sql.SQLException;
}
