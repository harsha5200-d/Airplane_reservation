package com.airlinereservation.util;

public final class ValidationUtil {
    private static final String EMAIL_PATTERN = "^[\\w.-]+@[\\w.-]+\\.\\w{2,}$";
    private static final String PHONE_PATTERN = "^[6-9]\\d{9}$";

    private ValidationUtil() {
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return isNotBlank(email) && email.matches(EMAIL_PATTERN);
    }

    public static boolean isValidPhone(String phone) {
        return isNotBlank(phone) && phone.matches(PHONE_PATTERN);
    }
}
