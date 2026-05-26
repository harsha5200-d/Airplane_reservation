package com.airlinereservation.util;

import java.util.concurrent.atomic.AtomicInteger;

public final class IdGenerator {
    private static final AtomicInteger BOOKING_COUNTER = new AtomicInteger(1000);

    private IdGenerator() {
    }

    public static void initialize(int lastBookingNumber) {
        BOOKING_COUNTER.set(Math.max(lastBookingNumber, 1000));
    }

    public static String nextBookingId() {
        return "BK" + BOOKING_COUNTER.incrementAndGet();
    }
}
