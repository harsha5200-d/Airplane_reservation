package com.airlinereservation.service;

import com.airlinereservation.exception.ReservationException;
import com.airlinereservation.model.Flight;
import com.airlinereservation.model.Passenger;
import com.airlinereservation.model.Reservation;
import com.airlinereservation.model.Seat;
import com.airlinereservation.repository.FlightDataAccess;
import com.airlinereservation.repository.ReservationRepository;
import com.airlinereservation.util.IdGenerator;
import com.airlinereservation.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.List;

public class ReservationService {
    private final FlightService flightService;
    private final FlightDataAccess flightRepository;
    private final ReservationRepository reservationRepository;

    public ReservationService(FlightService flightService, FlightDataAccess flightRepository,
                              ReservationRepository reservationRepository) {
        this.flightService = flightService;
        this.flightRepository = flightRepository;
        this.reservationRepository = reservationRepository;
    }

    public Reservation bookTicket(String flightId, String seatNumber, Passenger passenger)
            throws ReservationException {
        validatePassenger(passenger);

        Flight flight = flightService.getFlightById(flightId);
        if (flight == null) {
            throw new ReservationException("Flight not found: " + flightId);
        }

        Seat seat = flight.findSeat(seatNumber);
        if (seat == null) {
            throw new ReservationException("Invalid seat number: " + seatNumber);
        }
        if (!flightRepository.isSeatAvailable(flightId, seatNumber)) {
            throw new ReservationException("Seat already booked: " + seatNumber);
        }

        double totalAmount = flight.calculateFare(seat.getSeatClass());

        Reservation reservation = new Reservation(
                IdGenerator.nextBookingId(),
                flight,
                passenger,
                seat,
                totalAmount,
                LocalDateTime.now()
        );

        reservationRepository.save(reservation);
        seat.setBooked(true);
        return reservation;
    }

    public Reservation cancelBooking(String bookingId) throws ReservationException {
        Reservation reservation = reservationRepository.findByBookingId(bookingId);
        if (reservation == null) {
            throw new ReservationException("Booking not found: " + bookingId);
        }
        if (reservation.getStatus() == Reservation.Status.CANCELLED) {
            throw new ReservationException("Booking is already cancelled.");
        }

        Reservation cancelled = reservationRepository.cancel(bookingId);
        if (cancelled == null) {
            throw new ReservationException("Cancellation failed for booking: " + bookingId);
        }
        return cancelled;
    }

    public Reservation getBooking(String bookingId) {
        return reservationRepository.findByBookingId(bookingId);
    }

    public List<Reservation> getBookingsByEmail(String email) {
        return reservationRepository.findByPassengerEmail(email);
    }

    public List<Reservation> getAllBookings() {
        return reservationRepository.findAll();
    }

    private void validatePassenger(Passenger passenger) throws ReservationException {
        if (!ValidationUtil.isNotBlank(passenger.getFullName())) {
            throw new ReservationException("Passenger name is required.");
        }
        if (!ValidationUtil.isValidEmail(passenger.getEmail())) {
            throw new ReservationException("Invalid email address.");
        }
        if (!ValidationUtil.isValidPhone(passenger.getPhone())) {
            throw new ReservationException("Invalid phone number. Use 10-digit Indian mobile number.");
        }
        if (!ValidationUtil.isNotBlank(passenger.getIdProof())) {
            throw new ReservationException("ID proof (Aadhaar/Passport) is required.");
        }
    }
}
