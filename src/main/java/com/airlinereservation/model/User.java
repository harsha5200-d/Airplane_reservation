package com.airlinereservation.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int userId;
    private final String fullName;
    private final String email;
    private final String phone;
    private final String idProof;
    private final LocalDateTime registeredAt;

    public User(int userId, String fullName, String email, String phone, String idProof,
                LocalDateTime registeredAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.idProof = idProof;
        this.registeredAt = registeredAt;
    }

    public int getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getIdProof() {
        return idProof;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public Passenger toPassenger() {
        return new Passenger(fullName, email, phone, idProof);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof User)) {
            return false;
        }
        User user = (User) o;
        return userId == user.userId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }

    @Override
    public String toString() {
        return fullName + " <" + email + ">";
    }
}
