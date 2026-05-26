package com.airlinereservation.model;

import java.io.Serializable;
import java.util.Objects;

public class Passenger implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String fullName;
    private final String email;
    private final String phone;
    private final String idProof;

    public Passenger(String fullName, String email, String phone, String idProof) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.idProof = idProof;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Passenger)) {
            return false;
        }
        Passenger passenger = (Passenger) o;
        return Objects.equals(email, passenger.email)
                && Objects.equals(idProof, passenger.idProof);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email, idProof);
    }

    @Override
    public String toString() {
        return fullName + " | " + email + " | " + phone + " | ID: " + idProof;
    }
}
