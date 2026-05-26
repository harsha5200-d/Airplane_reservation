package com.airlinereservation.service;

import com.airlinereservation.exception.FlightException;
import com.airlinereservation.model.Flight;
import com.airlinereservation.support.InMemoryFlightRepository;
import com.airlinereservation.util.SeatLayoutFactory;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.Assert.assertTrue;

public class FlightServiceTest {
    private FlightService flightService;
    private InMemoryFlightRepository repository;

    @Before
    public void setUp() {
        repository = new InMemoryFlightRepository();
        flightService = new FlightService(repository);
    }

    @Test
    public void addFlightSuccess() throws FlightException {
        Flight flight = sampleFlight("AR901", LocalDate.now().plusDays(3));
        flightService.addFlight(flight);
        assertTrue(repository.existsById("AR901"));
    }

    @Test(expected = FlightException.class)
    public void rejectsDuplicateFlightId() throws FlightException {
        flightService.addFlight(sampleFlight("AR902", LocalDate.now().plusDays(2)));
        flightService.addFlight(sampleFlight("AR902", LocalDate.now().plusDays(4)));
    }

    @Test(expected = FlightException.class)
    public void rejectsPastDepartureDate() throws FlightException {
        flightService.addFlight(sampleFlight("AR903", LocalDate.now().minusDays(1)));
    }

    @Test(expected = FlightException.class)
    public void rejectsSameSourceAndDestination() throws FlightException {
        Flight flight = new Flight(
                "AR904", "TestAir", "Hyderabad", "Hyderabad",
                LocalDate.now().plusDays(2), LocalTime.of(10, 0),
                3000, SeatLayoutFactory.createStandardLayout());
        flightService.addFlight(flight);
    }

    private Flight sampleFlight(String flightId, LocalDate date) {
        return new Flight(
                flightId, "TestAir", "Hyderabad", "Bangalore",
                date, LocalTime.of(9, 30), 4000, SeatLayoutFactory.createStandardLayout());
    }
}
