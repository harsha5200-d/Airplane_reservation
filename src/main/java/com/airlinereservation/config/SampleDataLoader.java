package com.airlinereservation.config;

import com.airlinereservation.model.Flight;
import com.airlinereservation.repository.FlightRepository;
import com.airlinereservation.util.SeatLayoutFactory;

import java.time.LocalDate;
import java.time.LocalTime;

public final class SampleDataLoader {
    private SampleDataLoader() {
    }

    public static void loadIfEmpty(FlightRepository repository) {
        if (repository.countAll() > 0) {
            return;
        }

        LocalDate today = LocalDate.now();

        repository.save(new Flight(
                "AR101", "SkyWings",
                "Hyderabad", "Bangalore",
                today.plusDays(2), LocalTime.of(6, 30),
                4500, SeatLayoutFactory.createStandardLayout()));

        repository.save(new Flight(
                "AR102", "SkyWings",
                "Hyderabad", "Chennai",
                today.plusDays(2), LocalTime.of(14, 15),
                3800, SeatLayoutFactory.createStandardLayout()));

        repository.save(new Flight(
                "AR201", "AirIndia Express",
                "Bangalore", "Hyderabad",
                today.plusDays(3), LocalTime.of(9, 0),
                4200, SeatLayoutFactory.createStandardLayout()));

        repository.save(new Flight(
                "AR305", "IndiGo",
                "Delhi", "Hyderabad",
                today.plusDays(4), LocalTime.of(11, 45),
                5500, SeatLayoutFactory.createStandardLayout()));

        repository.save(new Flight(
                "AR306", "IndiGo",
                "Hyderabad", "Delhi",
                today.plusDays(5), LocalTime.of(18, 20),
                5600, SeatLayoutFactory.createStandardLayout()));

        repository.save(new Flight(
                "AR410", "Vistara",
                "Mumbai", "Hyderabad",
                today.plusDays(6), LocalTime.of(7, 50),
                6200, SeatLayoutFactory.createStandardLayout()));

        System.out.println("Sample flights loaded into MySQL database.");
    }
}
