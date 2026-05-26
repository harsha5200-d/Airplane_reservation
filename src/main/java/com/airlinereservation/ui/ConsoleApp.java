package com.airlinereservation.ui;

import com.airlinereservation.exception.AuthException;
import com.airlinereservation.exception.FlightException;
import com.airlinereservation.exception.ReservationException;
import com.airlinereservation.model.User;
import com.airlinereservation.model.BookingStats;
import com.airlinereservation.model.Flight;
import com.airlinereservation.model.Passenger;
import com.airlinereservation.model.Reservation;
import com.airlinereservation.model.Seat;
import com.airlinereservation.model.SeatClass;
import com.airlinereservation.service.AdminService;
import com.airlinereservation.service.AuthService;
import com.airlinereservation.service.FlightService;
import com.airlinereservation.service.ReservationService;
import com.airlinereservation.util.SeatLayoutFactory;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ConsoleApp {
    private final Scanner scanner = new Scanner(System.in);
    private final FlightService flightService;
    private final ReservationService reservationService;
    private final AdminService adminService;
    private final AuthService authService;

    public ConsoleApp(FlightService flightService, ReservationService reservationService,
                      AdminService adminService, AuthService authService) {
        this.flightService = flightService;
        this.reservationService = reservationService;
        this.adminService = adminService;
        this.authService = authService;
    }

    public void start() {
        printBanner();
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1:
                    viewAllFlights();
                    break;
                case 2:
                    searchFlights();
                    break;
                case 3:
                    viewFlightDetails();
                    break;
                case 4:
                    bookTicket();
                    break;
                case 5:
                    viewBooking();
                    break;
                case 6:
                    viewMyBookings();
                    break;
                case 7:
                    cancelBooking();
                    break;
                case 8:
                    openAdminPanel();
                    break;
                case 9:
                    registerUser();
                    break;
                case 10:
                    loginUser();
                    break;
                case 11:
                    logoutUser();
                    break;
                case 0:
                    System.out.println("\nThank you for using Airplane Reservation System. Safe travels!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void printBanner() {
        System.out.println("============================================================");
        System.out.println("       AIRPLANE RESERVATION SYSTEM (Core Java + JDBC)       ");
        System.out.println("============================================================");
        if (authService.isLoggedIn()) {
            User user = authService.getCurrentUser();
            System.out.println("Logged in as: " + user.getFullName() + " (" + user.getEmail() + ")");
        } else {
            System.out.println("Guest mode — Register or Login to auto-fill bookings");
        }
    }

    private void printMainMenu() {
        System.out.println("\n-------------------- MAIN MENU --------------------");
        System.out.println("1. View All Flights");
        System.out.println("2. Search Flights");
        System.out.println("3. View Flight Details & Seats");
        System.out.println("4. Book a Ticket");
        System.out.println("5. View Booking by ID");
        System.out.println("6. View My Bookings");
        System.out.println("7. Cancel Booking");
        System.out.println("8. Admin Panel");
        System.out.println("9. Register");
        System.out.println("10. Login");
        if (authService.isLoggedIn()) {
            System.out.println("11. Logout");
        }
        System.out.println("0. Exit");
        System.out.println("---------------------------------------------------");
    }

    private void registerUser() {
        String name = readLine("Full name: ");
        String email = readLine("Email: ");
        String phone = readLine("Phone (10 digits): ");
        String idProof = readLine("ID Proof (Aadhaar/Passport): ");
        String password = readLine("Password (min 6 chars): ");
        String confirm = readLine("Confirm password: ");

        if (!password.equals(confirm)) {
            System.out.println("Passwords do not match.");
            return;
        }

        try {
            User user = authService.register(name, email, phone, idProof, password);
            System.out.println("Registration successful! Welcome, " + user.getFullName() + ".");
        } catch (AuthException ex) {
            System.out.println("Registration failed: " + ex.getMessage());
        }
    }

    private void loginUser() {
        String email = readLine("Email: ");
        String password = readLine("Password: ");
        try {
            User user = authService.login(email, password);
            System.out.println("Login successful. Welcome back, " + user.getFullName() + "!");
        } catch (AuthException ex) {
            System.out.println("Login failed: " + ex.getMessage());
        }
    }

    private void logoutUser() {
        if (!authService.isLoggedIn()) {
            System.out.println("You are not logged in.");
            return;
        }
        authService.logout();
        System.out.println("Logged out successfully.");
    }

    private void openAdminPanel() {
        String pin = readLine("Enter Admin PIN: ");
        if (!adminService.authenticate(pin)) {
            System.out.println("Access denied. Invalid admin PIN.");
            return;
        }

        System.out.println("\nAdmin access granted.");
        boolean inAdmin = true;
        while (inAdmin) {
            printAdminMenu();
            int choice = readInt("Enter admin choice: ");
            switch (choice) {
                case 1:
                    addNewFlight();
                    break;
                case 2:
                    viewAllBookingsAdmin();
                    break;
                case 3:
                    viewBookingStats();
                    break;
                case 0:
                    inAdmin = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void printAdminMenu() {
        System.out.println("\n-------------------- ADMIN PANEL --------------------");
        System.out.println("1. Add New Flight");
        System.out.println("2. View All Bookings");
        System.out.println("3. Booking Statistics");
        System.out.println("0. Back to Main Menu");
        System.out.println("-----------------------------------------------------");
    }

    private void addNewFlight() {
        String flightId = readLine("Flight ID (e.g. AR501): ");
        if (flightService.getFlightById(flightId) != null) {
            System.out.println("Flight ID already exists.");
            return;
        }

        String airline = readLine("Airline name: ");
        String source = readLine("Source city: ");
        String destination = readLine("Destination city: ");
        LocalDate date = readRequiredDate("Departure date (yyyy-MM-dd): ");
        if (date == null) {
            return;
        }
        LocalTime time = readRequiredTime("Departure time (HH:mm): ");
        if (time == null) {
            return;
        }
        double baseFare = readDouble("Base fare (Rs.): ");
        if (baseFare <= 0) {
            System.out.println("Base fare must be greater than zero.");
            return;
        }

        Flight flight = new Flight(
                flightId.toUpperCase(),
                airline,
                source,
                destination,
                date,
                time,
                baseFare,
                SeatLayoutFactory.createStandardLayout()
        );

        try {
            adminService.addFlight(flight);
            System.out.println("\nFlight added successfully with standard seat layout (80 seats).");
            System.out.println(flight);
        } catch (FlightException ex) {
            System.out.println("Failed to add flight: " + ex.getMessage());
        }
    }

    private void viewAllBookingsAdmin() {
        List<Reservation> bookings = adminService.getAllBookings();
        if (bookings.isEmpty()) {
            System.out.println("No bookings in the system.");
            return;
        }
        System.out.println("\n--- All Bookings ---");
        bookings.forEach(this::printReservationDetails);
    }

    private void viewBookingStats() {
        BookingStats stats = adminService.getBookingStats();
        System.out.println("\n--- Booking Statistics ---");
        System.out.println("Total bookings    : " + stats.getTotalBookings());
        System.out.println("Confirmed         : " + stats.getConfirmedBookings());
        System.out.println("Cancelled         : " + stats.getCancelledBookings());
        System.out.println("Confirmed revenue : Rs." + String.format("%.2f", stats.getTotalRevenue()));
    }

    private void viewAllFlights() {
        List<Flight> flights = flightService.getAllFlights();
        if (flights.isEmpty()) {
            System.out.println("No flights available.");
            return;
        }
        System.out.println("\n--- Available Flights ---");
        flights.forEach(flight -> System.out.println(flight));
    }

    private void searchFlights() {
        String source = readLine("Source city (leave blank for any): ");
        String destination = readLine("Destination city (leave blank for any): ");
        LocalDate date = readOptionalDate("Travel date (yyyy-MM-dd, leave blank for any): ");

        List<Flight> results = flightService.searchFlights(source, destination, date);
        if (results.isEmpty()) {
            System.out.println("No flights match your search.");
            return;
        }
        System.out.println("\n--- Search Results ---");
        results.forEach(flight -> System.out.println(flight));
    }

    private void viewFlightDetails() {
        String flightId = readLine("Enter Flight ID: ");
        Flight flight = flightService.getFlightById(flightId);
        if (flight == null) {
            System.out.println("Flight not found.");
            return;
        }

        System.out.println("\n" + flight);
        System.out.println("\n--- Seat Map ---");
        for (SeatClass seatClass : SeatClass.values()) {
            System.out.println("\n" + seatClass + " (Fare: Rs."
                    + String.format("%.0f", flight.calculateFare(seatClass)) + ")");
            flight.getSeats().stream()
                    .filter(seat -> seat.getSeatClass() == seatClass)
                    .forEach(seat -> System.out.println("  " + seat));
        }
    }

    private void bookTicket() {
        String flightId = readLine("Enter Flight ID: ");
        Flight flight = flightService.getFlightById(flightId);
        if (flight == null) {
            System.out.println("Flight not found.");
            return;
        }

        System.out.println(flight);
        System.out.println("\nAvailable seats:");
        flight.getAvailableSeats().forEach(seat ->
                System.out.println("  " + seat.getSeatNumber() + " [" + seat.getSeatClass()
                        + "] Rs." + String.format("%.0f", flight.calculateFare(seat.getSeatClass()))));

        String seatNumber = readLine("Enter seat number (e.g. 12B): ");
        Passenger passenger = readPassengerDetails();

        try {
            Reservation reservation = reservationService.bookTicket(flightId, seatNumber, passenger);
            System.out.println("\nBooking confirmed successfully!");
            System.out.println(reservation);
        } catch (ReservationException ex) {
            System.out.println("Booking failed: " + ex.getMessage());
        }
    }

    private void viewBooking() {
        String bookingId = readLine("Enter Booking ID: ");
        Reservation reservation = reservationService.getBooking(bookingId);
        if (reservation == null) {
            System.out.println("No booking found with ID: " + bookingId);
            return;
        }
        printReservationDetails(reservation);
    }

    private Passenger readPassengerDetails() {
        if (authService.isLoggedIn()) {
            User user = authService.getCurrentUser();
            System.out.println("Using account: " + user.getFullName() + " | " + user.getEmail());
            String idProof = readLine("ID Proof [" + user.getIdProof() + "] (press Enter to keep): ");
            if (idProof.isEmpty()) {
                idProof = user.getIdProof();
            }
            return new Passenger(user.getFullName(), user.getEmail(), user.getPhone(), idProof);
        }

        String name = readLine("Passenger full name: ");
        String email = readLine("Email: ");
        String phone = readLine("Phone (10 digits): ");
        String idProof = readLine("ID Proof (Aadhaar/Passport): ");
        return new Passenger(name, email, phone, idProof);
    }

    private void viewMyBookings() {
        String email;
        if (authService.isLoggedIn()) {
            email = authService.getCurrentUser().getEmail();
            System.out.println("Bookings for: " + email);
        } else {
            email = readLine("Enter your email: ");
        }
        List<Reservation> bookings = reservationService.getBookingsByEmail(email);
        if (bookings.isEmpty()) {
            System.out.println("No bookings found for: " + email);
            return;
        }
        System.out.println("\n--- Your Bookings ---");
        bookings.forEach(this::printReservationDetails);
    }

    private void cancelBooking() {
        String bookingId = readLine("Enter Booking ID to cancel: ");
        try {
            Reservation reservation = reservationService.cancelBooking(bookingId);
            System.out.println("Booking cancelled successfully.");
            printReservationDetails(reservation);
        } catch (ReservationException ex) {
            System.out.println("Cancellation failed: " + ex.getMessage());
        }
    }

    private void printReservationDetails(Reservation reservation) {
        System.out.println("------------------------------------------------------------");
        System.out.println("Booking ID   : " + reservation.getBookingId());
        System.out.println("Status       : " + reservation.getStatus());
        System.out.println("Passenger    : " + reservation.getPassenger().getFullName());
        System.out.println("Email        : " + reservation.getPassenger().getEmail());
        System.out.println("Flight       : " + reservation.getFlight().getFlightId()
                + " | " + reservation.getFlight().getAirline());
        System.out.println("Route        : " + reservation.getFlight().getSource()
                + " -> " + reservation.getFlight().getDestination());
        System.out.println("Date & Time  : " + reservation.getFlight().getDepartureDate()
                + " " + reservation.getFlight().getDepartureTime());
        System.out.println("Seat         : " + reservation.getSeat().getSeatNumber()
                + " [" + reservation.getSeat().getSeatClass() + "]");
        System.out.println("Amount Paid  : Rs." + String.format("%.2f", reservation.getTotalAmount()));
        System.out.println("Booked At    : " + reservation.getBookedAt());
        System.out.println("------------------------------------------------------------");
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }

    private LocalDate readOptionalDate(String prompt) {
        String input = readLine(prompt);
        if (input.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(input);
        } catch (DateTimeParseException ex) {
            System.out.println("Invalid date format. Showing all dates.");
            return null;
        }
    }

    private LocalDate readRequiredDate(String prompt) {
        String input = readLine(prompt);
        try {
            return LocalDate.parse(input);
        } catch (DateTimeParseException ex) {
            System.out.println("Invalid date format. Use yyyy-MM-dd.");
            return null;
        }
    }

    private LocalTime readRequiredTime(String prompt) {
        String input = readLine(prompt);
        try {
            return LocalTime.parse(input);
        } catch (DateTimeParseException ex) {
            System.out.println("Invalid time format. Use HH:mm (e.g. 14:30).");
            return null;
        }
    }
}
