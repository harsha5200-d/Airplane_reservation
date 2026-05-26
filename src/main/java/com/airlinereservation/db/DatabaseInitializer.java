package com.airlinereservation.db;

import com.airlinereservation.exception.DatabaseException;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {
    private DatabaseInitializer() {
    }

    public static void initializeSchema() {
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(
                    "CREATE TABLE IF NOT EXISTS flights ("
                            + "flight_id VARCHAR(20) PRIMARY KEY, "
                            + "airline VARCHAR(100) NOT NULL, "
                            + "source_city VARCHAR(100) NOT NULL, "
                            + "destination_city VARCHAR(100) NOT NULL, "
                            + "departure_date DATE NOT NULL, "
                            + "departure_time TIME NOT NULL, "
                            + "base_fare DECIMAL(10,2) NOT NULL)"
            );

            statement.execute(
                    "CREATE TABLE IF NOT EXISTS seats ("
                            + "id INT AUTO_INCREMENT PRIMARY KEY, "
                            + "flight_id VARCHAR(20) NOT NULL, "
                            + "seat_number VARCHAR(10) NOT NULL, "
                            + "seat_class VARCHAR(30) NOT NULL, "
                            + "is_booked TINYINT(1) NOT NULL DEFAULT 0, "
                            + "CONSTRAINT fk_seats_flight FOREIGN KEY (flight_id) REFERENCES flights(flight_id) ON DELETE CASCADE, "
                            + "CONSTRAINT uq_flight_seat UNIQUE (flight_id, seat_number))"
            );

            statement.execute(
                    "CREATE TABLE IF NOT EXISTS reservations ("
                            + "booking_id VARCHAR(20) PRIMARY KEY, "
                            + "flight_id VARCHAR(20) NOT NULL, "
                            + "seat_number VARCHAR(10) NOT NULL, "
                            + "passenger_name VARCHAR(150) NOT NULL, "
                            + "passenger_email VARCHAR(150) NOT NULL, "
                            + "passenger_phone VARCHAR(20) NOT NULL, "
                            + "passenger_id_proof VARCHAR(50) NOT NULL, "
                            + "total_amount DECIMAL(10,2) NOT NULL, "
                            + "status VARCHAR(20) NOT NULL, "
                            + "booked_at DATETIME NOT NULL, "
                            + "CONSTRAINT fk_reservations_flight FOREIGN KEY (flight_id) REFERENCES flights(flight_id))"
            );

            statement.execute(
                    "CREATE TABLE IF NOT EXISTS users ("
                            + "user_id INT AUTO_INCREMENT PRIMARY KEY, "
                            + "full_name VARCHAR(150) NOT NULL, "
                            + "email VARCHAR(150) NOT NULL UNIQUE, "
                            + "phone VARCHAR(20) NOT NULL, "
                            + "id_proof VARCHAR(50) NOT NULL, "
                            + "password_salt VARCHAR(64) NOT NULL, "
                            + "password_hash VARCHAR(128) NOT NULL, "
                            + "registered_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP)"
            );
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to initialize database schema.", ex);
        }
    }
}
