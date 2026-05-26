package com.airlinereservation.repository;

import com.airlinereservation.model.User;

public interface UserDataAccess {
    boolean existsByEmail(String email);

    void save(String fullName, String email, String phone, String idProof, String salt, String passwordHash);

    User findByEmail(String email);

    String findPasswordHashByEmail(String email);

    String findSaltByEmail(String email);
}
