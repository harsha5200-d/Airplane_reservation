package com.airlinereservation.util;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ValidationUtilTest {

    @Test
    public void acceptsValidEmail() {
        assertTrue(ValidationUtil.isValidEmail("student@sreyas.ac.in"));
    }

    @Test
    public void rejectsInvalidEmail() {
        assertFalse(ValidationUtil.isValidEmail("not-an-email"));
    }

    @Test
    public void acceptsValidIndianMobile() {
        assertTrue(ValidationUtil.isValidPhone("9876543210"));
    }

    @Test
    public void rejectsShortPhone() {
        assertFalse(ValidationUtil.isValidPhone("12345"));
    }

    @Test
    public void isNotBlankRejectsNullAndWhitespace() {
        assertFalse(ValidationUtil.isNotBlank(null));
        assertFalse(ValidationUtil.isNotBlank("   "));
        assertTrue(ValidationUtil.isNotBlank("Hyderabad"));
    }
}
