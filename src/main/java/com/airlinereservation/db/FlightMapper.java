package com.airlinereservation.db;

import com.airlinereservation.model.Flight;
import com.airlinereservation.model.Seat;
import com.airlinereservation.model.SeatClass;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FlightMapper {
    private FlightMapper() {
    }

    public static List<Flight> mapFlightsWithSeats(ResultSet resultSet) throws SQLException {
        Map<String, FlightBuilder> builders = new LinkedHashMap<String, FlightBuilder>();

        while (resultSet.next()) {
            String flightId = resultSet.getString("flight_id");
            FlightBuilder builder = builders.get(flightId);
            if (builder == null) {
                builder = new FlightBuilder(
                        flightId,
                        resultSet.getString("airline"),
                        resultSet.getString("source_city"),
                        resultSet.getString("destination_city"),
                        resultSet.getDate("departure_date").toLocalDate(),
                        toLocalTime(resultSet.getTime("departure_time")),
                        resultSet.getDouble("base_fare")
                );
                builders.put(flightId, builder);
            }

            String seatNumber = resultSet.getString("seat_number");
            if (seatNumber != null) {
                Seat seat = new Seat(
                        seatNumber,
                        SeatClass.valueOf(resultSet.getString("seat_class"))
                );
                seat.setBooked(resultSet.getBoolean("is_booked"));
                builder.addSeat(seat);
            }
        }

        List<Flight> flights = new ArrayList<Flight>();
        for (FlightBuilder builder : builders.values()) {
            flights.add(builder.build());
        }
        return flights;
    }

    private static LocalTime toLocalTime(Time time) {
        return time.toLocalTime();
    }

    private static final class FlightBuilder {
        private final String flightId;
        private final String airline;
        private final String source;
        private final String destination;
        private final LocalDate departureDate;
        private final LocalTime departureTime;
        private final double baseFare;
        private final List<Seat> seats = new ArrayList<Seat>();

        private FlightBuilder(String flightId, String airline, String source, String destination,
                            LocalDate departureDate, LocalTime departureTime, double baseFare) {
            this.flightId = flightId;
            this.airline = airline;
            this.source = source;
            this.destination = destination;
            this.departureDate = departureDate;
            this.departureTime = departureTime;
            this.baseFare = baseFare;
        }

        private void addSeat(Seat seat) {
            seats.add(seat);
        }

        private Flight build() {
            return new Flight(flightId, airline, source, destination, departureDate, departureTime, baseFare, seats);
        }
    }
}
