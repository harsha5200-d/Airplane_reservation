package com.airlinereservation.repository;

import com.airlinereservation.db.DatabaseConnection;
import com.airlinereservation.db.FlightMapper;
import com.airlinereservation.exception.DatabaseException;
import com.airlinereservation.model.Flight;
import com.airlinereservation.model.Seat;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FlightRepository implements FlightDataAccess {
    private static final String SELECT_WITH_SEATS =
            "SELECT f.flight_id, f.airline, f.source_city, f.destination_city, "
                    + "f.departure_date, f.departure_time, f.base_fare, "
                    + "s.seat_number, s.seat_class, s.is_booked "
                    + "FROM flights f "
                    + "LEFT JOIN seats s ON f.flight_id = s.flight_id ";

    @Override
    public List<Flight> findAll() {
        return queryFlights(SELECT_WITH_SEATS + "ORDER BY f.departure_date, f.departure_time, s.seat_number");
    }

    @Override
    public Flight findById(String flightId) {
        List<Flight> flights = queryFlights(
                SELECT_WITH_SEATS + "WHERE f.flight_id = ? ORDER BY s.seat_number",
                flightId
        );
        return flights.isEmpty() ? null : flights.get(0);
    }

    @Override
    public List<Flight> search(String source, String destination, LocalDate date) {
        StringBuilder sql = new StringBuilder(SELECT_WITH_SEATS).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<Object>();

        if (source != null && !source.trim().isEmpty()) {
            sql.append("AND LOWER(f.source_city) = LOWER(?) ");
            params.add(source.trim());
        }
        if (destination != null && !destination.trim().isEmpty()) {
            sql.append("AND LOWER(f.destination_city) = LOWER(?) ");
            params.add(destination.trim());
        }
        if (date != null) {
            sql.append("AND f.departure_date = ? ");
            params.add(Date.valueOf(date));
        }
        sql.append("ORDER BY f.departure_time, s.seat_number");

        return queryFlights(sql.toString(), params.toArray());
    }

    @Override
    public void save(Flight flight) {
        Connection connection = null;
        try {
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false);

            insertFlight(connection, flight);
            insertSeats(connection, flight);

            connection.commit();
        } catch (SQLException ex) {
            rollback(connection);
            throw new DatabaseException("Failed to save flight: " + flight.getFlightId(), ex);
        } finally {
            closeConnection(connection);
        }
    }

    @Override
    public boolean existsById(String flightId) {
        String sql = "SELECT 1 FROM flights WHERE flight_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, flightId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to check flight existence.", ex);
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM flights";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            return resultSet.getInt(1);
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to count flights.", ex);
        }
    }

    @Override
    public boolean isSeatAvailable(String flightId, String seatNumber) {
        String sql = "SELECT is_booked FROM seats WHERE flight_id = ? AND seat_number = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, flightId);
            statement.setString(2, seatNumber);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return false;
                }
                return !resultSet.getBoolean("is_booked");
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to check seat availability.", ex);
        }
    }

    @Override
    public void updateSeatBooked(String flightId, String seatNumber, boolean booked) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            updateSeatBooked(connection, flightId, seatNumber, booked);
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to update seat status.", ex);
        }
    }

    @Override
    public void updateSeatBooked(Connection connection, String flightId, String seatNumber, boolean booked)
            throws SQLException {
        String sql = "UPDATE seats SET is_booked = ? WHERE flight_id = ? AND seat_number = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, booked);
            statement.setString(2, flightId);
            statement.setString(3, seatNumber);
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new DatabaseException("Seat not found: " + seatNumber);
            }
        }
    }

    private void insertFlight(Connection connection, Flight flight) throws SQLException {
        String sql = "INSERT INTO flights (flight_id, airline, source_city, destination_city, "
                + "departure_date, departure_time, base_fare) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, flight.getFlightId());
            statement.setString(2, flight.getAirline());
            statement.setString(3, flight.getSource());
            statement.setString(4, flight.getDestination());
            statement.setDate(5, Date.valueOf(flight.getDepartureDate()));
            statement.setTime(6, Time.valueOf(flight.getDepartureTime()));
            statement.setDouble(7, flight.getBaseFare());
            statement.executeUpdate();
        }
    }

    private void insertSeats(Connection connection, Flight flight) throws SQLException {
        String sql = "INSERT INTO seats (flight_id, seat_number, seat_class, is_booked) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Seat seat : flight.getSeats()) {
                statement.setString(1, flight.getFlightId());
                statement.setString(2, seat.getSeatNumber());
                statement.setString(3, seat.getSeatClass().name());
                statement.setBoolean(4, seat.isBooked());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private List<Flight> queryFlights(String sql, Object... params) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setParameters(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                return FlightMapper.mapFlightsWithSeats(resultSet);
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to query flights.", ex);
        }
    }

    private void setParameters(PreparedStatement statement, Object... params) throws SQLException {
        for (int index = 0; index < params.length; index++) {
            statement.setObject(index + 1, params[index]);
        }
    }

    private void rollback(Connection connection) {
        if (connection != null) {
            try {
                connection.rollback();
            } catch (SQLException ignored) {
                // ignore rollback failure
            }
        }
    }

    private void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.setAutoCommit(true);
                connection.close();
            } catch (SQLException ignored) {
                // ignore close failure
            }
        }
    }
}
