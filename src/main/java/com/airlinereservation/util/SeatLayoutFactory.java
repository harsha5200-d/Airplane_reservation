package com.airlinereservation.util;

import com.airlinereservation.model.Seat;
import com.airlinereservation.model.SeatClass;

import java.util.ArrayList;
import java.util.List;

public final class SeatLayoutFactory {
    private SeatLayoutFactory() {
    }

    public static List<Seat> createStandardLayout() {
        List<Seat> seats = new ArrayList<>();

        for (int row = 1; row <= 3; row++) {
            seats.add(new Seat(row + "A", SeatClass.BUSINESS));
            seats.add(new Seat(row + "B", SeatClass.BUSINESS));
            seats.add(new Seat(row + "C", SeatClass.BUSINESS));
            seats.add(new Seat(row + "D", SeatClass.BUSINESS));
        }

        for (int row = 4; row <= 8; row++) {
            seats.add(new Seat(row + "A", SeatClass.PREMIUM_ECONOMY));
            seats.add(new Seat(row + "B", SeatClass.PREMIUM_ECONOMY));
            seats.add(new Seat(row + "C", SeatClass.PREMIUM_ECONOMY));
            seats.add(new Seat(row + "D", SeatClass.PREMIUM_ECONOMY));
        }

        for (int row = 9; row <= 20; row++) {
            seats.add(new Seat(row + "A", SeatClass.ECONOMY));
            seats.add(new Seat(row + "B", SeatClass.ECONOMY));
            seats.add(new Seat(row + "C", SeatClass.ECONOMY));
            seats.add(new Seat(row + "D", SeatClass.ECONOMY));
        }

        return seats;
    }
}
