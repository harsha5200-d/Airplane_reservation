package com.airlinereservation.repository;

import com.airlinereservation.db.DatabaseConnection;
import com.airlinereservation.exception.DatabaseException;
import com.airlinereservation.model.Flight;
import com.airlinereservation.model.Passenger;
import com.airlinereservation.model.Reservation;
import com.airlinereservation.model.Seat;
import com.airlinereservation.model.SeatClass;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationRepository {
    private final FlightDataAccess flightRepository;

    public ReservationRepository(FlightDataAccess flightRepository) {
        this.flightRepository = flightRepository;
    }

    public void save(Reservation reservation) {
        Connection connection = null;
        try {
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false);

            flightRepository.updateSeatBooked(
                    connection,
                    reservation.getFlight().getFlightId(),
                    reservation.getSeat().getSeatNumber(),
                    true
            );
            insertReservation(connection, reservation);

            connection.commit();
        } catch (RuntimeException ex) {
            rollback(connection);
            throw ex;
        } catch (SQLException ex) {
            rollback(connection);
            throw new DatabaseException("Failed to save reservation.", ex);
        } finally {
            closeConnection(connection);
        }
    }

    public Reservation cancel(String bookingId) {
        Reservation reservation = findByBookingId(bookingId);
        if (reservation == null) {
            return null;
        }

        Connection connection = null;
        try {
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false);

            updateStatus(connection, bookingId, Reservation.Status.CANCELLED);
            flightRepository.updateSeatBooked(
                    connection,
                    reservation.getFlight().getFlightId(),
                    reservation.getSeat().getSeatNumber(),
                    false
            );

            connection.commit();
            reservation.setStatus(Reservation.Status.CANCELLED);
            reservation.getSeat().setBooked(false);
            return reservation;
        } catch (RuntimeException ex) {
            rollback(connection);
            throw ex;
        } catch (SQLException ex) {
            rollback(connection);
            throw new DatabaseException("Failed to cancel reservation.", ex);
        } finally {
            closeConnection(connection);
        }
    }

    public Reservation findByBookingId(String bookingId) {
        return findReservations("WHERE r.booking_id = ?", bookingId).stream().findFirst().orElse(null);
    }

    public List<Reservation> findByPassengerEmail(String email) {
        return findReservations(
                "WHERE LOWER(r.passenger_email) = LOWER(?) ORDER BY r.booked_at DESC",
                email
        );
    }

    public List<Reservation> findAll() {
        return findReservations("ORDER BY r.booked_at DESC");
    }

    public int findMaxBookingNumber() {
        String sql = "SELECT booking_id FROM reservations WHERE booking_id LIKE 'BK%' "
                + "ORDER BY CAST(SUBSTRING(booking_id, 3) AS UNSIGNED) DESC LIMIT 1";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                return 1000;
            }
            String bookingId = resultSet.getString("booking_id");
            return Integer.parseInt(bookingId.substring(2));
        } catch (SQLException | NumberFormatException ex) {
            return 1000;
        }
    }

    private List<Reservation> findReservations(String whereClause, Object... params) {
        String sql = "SELECT r.booking_id, r.flight_id, r.seat_number, r.passenger_name, r.passenger_email, "
                + "r.passenger_phone, r.passenger_id_proof, r.total_amount, r.status, r.booked_at, "
                + "s.seat_class, s.is_booked, "
                + "f.airline, f.source_city, f.destination_city, f.departure_date, f.departure_time, f.base_fare "
                + "FROM reservations r "
                + "JOIN flights f ON r.flight_id = f.flight_id "
                + "JOIN seats s ON r.flight_id = s.flight_id AND r.seat_number = s.seat_number "
                + whereClause;

        List<Reservation> reservations = new ArrayList<Reservation>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int index = 0; index < params.length; index++) {
                statement.setObject(index + 1, params[index]);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    reservations.add(mapReservation(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to query reservations.", ex);
        }
        return reservations;
    }

    private Reservation mapReservation(ResultSet resultSet) throws SQLException {
        Seat seat = new Seat(
                resultSet.getString("seat_number"),
                SeatClass.valueOf(resultSet.getString("seat_class"))
        );
        seat.setBooked(resultSet.getBoolean("is_booked"));

        Flight flight = new Flight(
                resultSet.getString("flight_id"),
                resultSet.getString("airline"),
                resultSet.getString("source_city"),
                resultSet.getString("destination_city"),
                resultSet.getDate("departure_date").toLocalDate(),
                resultSet.getTime("departure_time").toLocalTime(),
                resultSet.getDouble("base_fare"),
                new ArrayList<Seat>()
        );

        Passenger passenger = new Passenger(
                resultSet.getString("passenger_name"),
                resultSet.getString("passenger_email"),
                resultSet.getString("passenger_phone"),
                resultSet.getString("passenger_id_proof")
        );

        Reservation reservation = new Reservation(
                resultSet.getString("booking_id"),
                flight,
                passenger,
                seat,
                resultSet.getDouble("total_amount"),
                toLocalDateTime(resultSet.getTimestamp("booked_at"))
        );
        reservation.setStatus(Reservation.Status.valueOf(resultSet.getString("status")));
        return reservation;
    }

    private void insertReservation(Connection connection, Reservation reservation) throws SQLException {
        String sql = "INSERT INTO reservations (booking_id, flight_id, seat_number, passenger_name, "
                + "passenger_email, passenger_phone, passenger_id_proof, total_amount, status, booked_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, reservation.getBookingId());
            statement.setString(2, reservation.getFlight().getFlightId());
            statement.setString(3, reservation.getSeat().getSeatNumber());
            statement.setString(4, reservation.getPassenger().getFullName());
            statement.setString(5, reservation.getPassenger().getEmail());
            statement.setString(6, reservation.getPassenger().getPhone());
            statement.setString(7, reservation.getPassenger().getIdProof());
            statement.setDouble(8, reservation.getTotalAmount());
            statement.setString(9, reservation.getStatus().name());
            statement.setTimestamp(10, Timestamp.valueOf(reservation.getBookedAt()));
            statement.executeUpdate();
        }
    }

    private void updateStatus(Connection connection, String bookingId, Reservation.Status status)
            throws SQLException {
        String sql = "UPDATE reservations SET status = ? WHERE booking_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            statement.setString(2, bookingId);
            statement.executeUpdate();
        }
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp.toLocalDateTime();
    }

    private void rollback(Connection connection) {
        if (connection != null) {
            try {
                connection.rollback();
            } catch (SQLException ignored) {
                // ignore
            }
        }
    }

    private void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.setAutoCommit(true);
                connection.close();
            } catch (SQLException ignored) {
                // ignore
            }
        }
    }
}
