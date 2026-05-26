package com.airlinereservation.service;

import com.airlinereservation.db.DatabaseConnection;
import com.airlinereservation.exception.DatabaseException;
import com.airlinereservation.exception.FlightException;
import com.airlinereservation.model.BookingStats;
import com.airlinereservation.model.Flight;
import com.airlinereservation.model.Reservation;
import com.airlinereservation.repository.ReservationRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class AdminService {
    private static final String DEFAULT_ADMIN_PIN = "admin123";

    private final FlightService flightService;
    private final ReservationRepository reservationRepository;
    private final String adminPin;

    public AdminService(FlightService flightService, ReservationRepository reservationRepository) {
        this(flightService, reservationRepository, DEFAULT_ADMIN_PIN);
    }

    public AdminService(FlightService flightService, ReservationRepository reservationRepository, String adminPin) {
        this.flightService = flightService;
        this.reservationRepository = reservationRepository;
        this.adminPin = adminPin != null && !adminPin.trim().isEmpty() ? adminPin.trim() : DEFAULT_ADMIN_PIN;
    }

    public static String loadAdminPin() {
        return DatabaseConnection.getProperty("admin.pin", DEFAULT_ADMIN_PIN);
    }

    public boolean authenticate(String enteredPin) {
        return adminPin.equals(enteredPin != null ? enteredPin.trim() : "");
    }

    public void addFlight(Flight flight) throws FlightException {
        flightService.addFlight(flight);
    }

    public List<Reservation> getAllBookings() {
        return reservationRepository.findAll();
    }

    public BookingStats getBookingStats() {
        String sql = "SELECT "
                + "COUNT(*) AS total, "
                + "SUM(CASE WHEN status = 'CONFIRMED' THEN 1 ELSE 0 END) AS confirmed, "
                + "SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled, "
                + "COALESCE(SUM(CASE WHEN status = 'CONFIRMED' THEN total_amount ELSE 0 END), 0) AS revenue "
                + "FROM reservations";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            return new BookingStats(
                    resultSet.getInt("total"),
                    resultSet.getInt("confirmed"),
                    resultSet.getInt("cancelled"),
                    resultSet.getDouble("revenue")
            );
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load booking statistics.", ex);
        }
    }
}
