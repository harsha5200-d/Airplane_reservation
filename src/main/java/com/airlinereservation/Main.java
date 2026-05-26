package com.airlinereservation;

import com.airlinereservation.config.SampleDataLoader;
import com.airlinereservation.db.DatabaseConnection;
import com.airlinereservation.db.DatabaseInitializer;
import com.airlinereservation.exception.DatabaseException;
import com.airlinereservation.repository.FlightRepository;
import com.airlinereservation.repository.ReservationRepository;
import com.airlinereservation.repository.UserRepository;
import com.airlinereservation.service.AdminService;
import com.airlinereservation.service.AuthService;
import com.airlinereservation.service.FlightService;
import com.airlinereservation.service.ReservationService;
import com.airlinereservation.ui.ConsoleApp;
import com.airlinereservation.util.IdGenerator;

public class Main {
    public static void main(String[] args) {
        try {
            DatabaseConnection.initialize();
            Runtime.getRuntime().addShutdownHook(new Thread(DatabaseConnection::shutdown));
            DatabaseInitializer.initializeSchema();

            FlightRepository flightRepository = new FlightRepository();
            ReservationRepository reservationRepository = new ReservationRepository(flightRepository);

            IdGenerator.initialize(reservationRepository.findMaxBookingNumber());
            SampleDataLoader.loadIfEmpty(flightRepository);

            FlightService flightService = new FlightService(flightRepository);
            ReservationService reservationService = new ReservationService(
                    flightService, flightRepository, reservationRepository);
            AdminService adminService = new AdminService(
                    flightService,
                    reservationRepository,
                    AdminService.loadAdminPin()
            );
            AuthService authService = new AuthService(new UserRepository());

            ConsoleApp app = new ConsoleApp(flightService, reservationService, adminService, authService);
            app.start();
        } catch (DatabaseException ex) {
            System.err.println("Database error: " + ex.getMessage());
            if (ex.getCause() != null) {
                System.err.println("Cause: " + ex.getCause().getMessage());
            }
            printSetupHelp();
        } finally {
            DatabaseConnection.shutdown();
        }
    }

    private static void printSetupHelp() {
        System.err.println("\nSetup steps:");
        System.err.println("1. Install MySQL and create database: airline_reservation");
        System.err.println("2. Run setup.bat (downloads JDBC + HikariCP jars)");
        System.err.println("3. Edit db.properties with MySQL credentials");
        System.err.println("4. Run run.bat");
    }
}
