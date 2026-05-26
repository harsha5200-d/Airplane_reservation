package com.airlinereservation.service;

import com.airlinereservation.exception.AuthException;
import com.airlinereservation.model.User;
import com.airlinereservation.support.InMemoryUserRepository;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class AuthServiceTest {
    private AuthService authService;

    @Before
    public void setUp() {
        authService = new AuthService(new InMemoryUserRepository());
    }

    @Test
    public void registerAndLoginSuccess() throws AuthException {
        User registered = authService.register(
                "Ravi Kumar", "ravi@test.com", "9876543210", "AADHAAR1234", "password1");
        assertNotNull(registered);
        assertTrue(authService.isLoggedIn());

        authService.logout();
        User loggedIn = authService.login("ravi@test.com", "password1");
        assertEquals("Ravi Kumar", loggedIn.getFullName());
    }

    @Test(expected = AuthException.class)
    public void rejectsDuplicateEmail() throws AuthException {
        authService.register("User One", "dup@test.com", "9876543210", "ID1", "password1");
        authService.register("User Two", "dup@test.com", "9876543211", "ID2", "password2");
    }

    @Test(expected = AuthException.class)
    public void rejectsInvalidLogin() throws AuthException {
        authService.register("User", "user@test.com", "9876543210", "ID1", "password1");
        authService.logout();
        authService.login("user@test.com", "wrong");
    }

    @Test(expected = AuthException.class)
    public void rejectsWeakPassword() throws AuthException {
        authService.register("User", "weak@test.com", "9876543210", "ID1", "123");
    }
}
