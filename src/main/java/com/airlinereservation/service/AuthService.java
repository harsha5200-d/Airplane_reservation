package com.airlinereservation.service;

import com.airlinereservation.exception.AuthException;
import com.airlinereservation.model.User;
import com.airlinereservation.repository.UserDataAccess;
import com.airlinereservation.util.PasswordUtil;
import com.airlinereservation.util.ValidationUtil;

public class AuthService {
    private final UserDataAccess userRepository;
    private User currentUser;

    public AuthService(UserDataAccess userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String fullName, String email, String phone, String idProof, String password)
            throws AuthException {
        validateRegistration(fullName, email, phone, idProof, password);

        if (userRepository.existsByEmail(email)) {
            throw new AuthException("An account with this email already exists.");
        }

        String salt = PasswordUtil.generateSalt();
        String passwordHash = PasswordUtil.hashPassword(password, salt);
        userRepository.save(fullName, email, phone, idProof, salt, passwordHash);

        User user = userRepository.findByEmail(email);
        currentUser = user;
        return user;
    }

    public User login(String email, String password) throws AuthException {
        if (!ValidationUtil.isValidEmail(email)) {
            throw new AuthException("Invalid email address.");
        }
        if (!ValidationUtil.isNotBlank(password)) {
            throw new AuthException("Password is required.");
        }

        String salt = userRepository.findSaltByEmail(email);
        String storedHash = userRepository.findPasswordHashByEmail(email);
        if (salt == null || storedHash == null) {
            throw new AuthException("Invalid email or password.");
        }

        if (!PasswordUtil.verify(password, salt, storedHash)) {
            throw new AuthException("Invalid email or password.");
        }

        currentUser = userRepository.findByEmail(email);
        return currentUser;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    private void validateRegistration(String fullName, String email, String phone,
                                      String idProof, String password) throws AuthException {
        if (!ValidationUtil.isNotBlank(fullName)) {
            throw new AuthException("Full name is required.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new AuthException("Invalid email address.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            throw new AuthException("Invalid phone number. Use 10-digit Indian mobile number.");
        }
        if (!ValidationUtil.isNotBlank(idProof)) {
            throw new AuthException("ID proof (Aadhaar/Passport) is required.");
        }
        if (!PasswordUtil.isStrongEnough(password)) {
            throw new AuthException("Password must be at least 6 characters.");
        }
    }
}
