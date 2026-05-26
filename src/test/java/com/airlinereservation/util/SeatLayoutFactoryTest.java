package com.airlinereservation.util;

import com.airlinereservation.model.SeatClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SeatLayoutFactoryTest {

    @Test
    public void createsStandardLayoutWith80Seats() {
        assertEquals(80, SeatLayoutFactory.createStandardLayout().size());
    }

    @Test
    public void includesAllSeatClasses() {
        long business = SeatLayoutFactory.createStandardLayout().stream()
                .filter(seat -> seat.getSeatClass() == SeatClass.BUSINESS).count();
        long premium = SeatLayoutFactory.createStandardLayout().stream()
                .filter(seat -> seat.getSeatClass() == SeatClass.PREMIUM_ECONOMY).count();
        long economy = SeatLayoutFactory.createStandardLayout().stream()
                .filter(seat -> seat.getSeatClass() == SeatClass.ECONOMY).count();

        assertEquals(12, business);
        assertEquals(20, premium);
        assertEquals(48, economy);
    }
}
