package com.airlinereservation.service;

import com.airlinereservation.exception.FlightException;
import com.airlinereservation.model.Flight;
import com.airlinereservation.repository.FlightDataAccess;
import com.airlinereservation.util.ValidationUtil;

import java.time.LocalDate;
import java.util.List;

public class FlightService {
    private final FlightDataAccess flightRepository;

    public FlightService(FlightDataAccess flightRepository) {
        this.flightRepository = flightRepository;
    }

    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    public Flight getFlightById(String flightId) {
        return flightRepository.findById(flightId);
    }

    public List<Flight> searchFlights(String source, String destination, LocalDate date) {
        return flightRepository.search(source, destination, date);
    }

    public void addFlight(Flight flight) throws FlightException {
        validateFlight(flight);
        if (flightRepository.existsById(flight.getFlightId())) {
            throw new FlightException("Flight ID already exists: " + flight.getFlightId());
        }
        flightRepository.save(flight);
    }

    private void validateFlight(Flight flight) throws FlightException {
        if (!ValidationUtil.isNotBlank(flight.getFlightId())) {
            throw new FlightException("Flight ID is required.");
        }
        if (!ValidationUtil.isNotBlank(flight.getAirline())) {
            throw new FlightException("Airline name is required.");
        }
        if (!ValidationUtil.isNotBlank(flight.getSource())) {
            throw new FlightException("Source city is required.");
        }
        if (!ValidationUtil.isNotBlank(flight.getDestination())) {
            throw new FlightException("Destination city is required.");
        }
        if (flight.getSource().equalsIgnoreCase(flight.getDestination())) {
            throw new FlightException("Source and destination cannot be the same.");
        }
        if (flight.getDepartureDate().isBefore(LocalDate.now())) {
            throw new FlightException("Departure date cannot be in the past.");
        }
        if (flight.getBaseFare() <= 0) {
            throw new FlightException("Base fare must be greater than zero.");
        }
        if (flight.getSeats() == null || flight.getSeats().isEmpty()) {
            throw new FlightException("Flight must have at least one seat.");
        }
    }
}
