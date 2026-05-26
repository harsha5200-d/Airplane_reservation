package com.airlinereservation.util;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class PasswordUtilTest {

    @Test
    public void hashAndVerifyMatchingPassword() {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword("secret123", salt);
        assertTrue(PasswordUtil.verify("secret123", salt, hash));
    }

    @Test
    public void rejectsWrongPassword() {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword("secret123", salt);
        assertFalse(PasswordUtil.verify("wrongpass", salt, hash));
    }

    @Test
    public void generatesDifferentSalts() {
        String salt1 = PasswordUtil.generateSalt();
        String salt2 = PasswordUtil.generateSalt();
        assertNotEquals(salt1, salt2);
    }

    @Test
    public void checksPasswordStrength() {
        assertFalse(PasswordUtil.isStrongEnough("12345"));
        assertTrue(PasswordUtil.isStrongEnough("123456"));
    }
}
