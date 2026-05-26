package com.airlinereservation.support;

import com.airlinereservation.model.User;
import com.airlinereservation.repository.UserDataAccess;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class InMemoryUserRepository implements UserDataAccess {
    private final AtomicInteger idSequence = new AtomicInteger(1);
    private final Map<String, StoredUser> usersByEmail = new HashMap<String, StoredUser>();

    @Override
    public boolean existsByEmail(String email) {
        return usersByEmail.containsKey(email.toLowerCase());
    }

    @Override
    public void save(String fullName, String email, String phone, String idProof, String salt, String passwordHash) {
        StoredUser stored = new StoredUser();
        stored.userId = idSequence.getAndIncrement();
        stored.fullName = fullName;
        stored.email = email;
        stored.phone = phone;
        stored.idProof = idProof;
        stored.salt = salt;
        stored.passwordHash = passwordHash;
        stored.registeredAt = LocalDateTime.now();
        usersByEmail.put(email.toLowerCase(), stored);
    }

    @Override
    public User findByEmail(String email) {
        StoredUser stored = usersByEmail.get(email.toLowerCase());
        if (stored == null) {
            return null;
        }
        return new User(stored.userId, stored.fullName, stored.email, stored.phone,
                stored.idProof, stored.registeredAt);
    }

    @Override
    public String findPasswordHashByEmail(String email) {
        StoredUser stored = usersByEmail.get(email.toLowerCase());
        return stored == null ? null : stored.passwordHash;
    }

    @Override
    public String findSaltByEmail(String email) {
        StoredUser stored = usersByEmail.get(email.toLowerCase());
        return stored == null ? null : stored.salt;
    }

    private static class StoredUser {
        private int userId;
        private String fullName;
        private String email;
        private String phone;
        private String idProof;
        private String salt;
        private String passwordHash;
        private LocalDateTime registeredAt;
    }
}
