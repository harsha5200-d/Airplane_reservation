package com.airlinereservation.repository;

import com.airlinereservation.db.DatabaseConnection;
import com.airlinereservation.exception.DatabaseException;
import com.airlinereservation.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class UserRepository implements UserDataAccess {

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to check user email.", ex);
        }
    }

    @Override
    public void save(String fullName, String email, String phone, String idProof,
                     String salt, String passwordHash) {
        String sql = "INSERT INTO users (full_name, email, phone, id_proof, password_salt, password_hash) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, phone);
            statement.setString(4, idProof);
            statement.setString(5, salt);
            statement.setString(6, passwordHash);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to register user.", ex);
        }
    }

    @Override
    public User findByEmail(String email) {
        String sql = "SELECT user_id, full_name, email, phone, id_proof, registered_at "
                + "FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return mapUser(resultSet);
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to find user.", ex);
        }
    }

    @Override
    public String findPasswordHashByEmail(String email) {
        return findCredentialColumn(email, "password_hash");
    }

    @Override
    public String findSaltByEmail(String email) {
        return findCredentialColumn(email, "password_salt");
    }

    private String findCredentialColumn(String email, String column) {
        String sql = "SELECT " + column + " FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return resultSet.getString(column);
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to load user credentials.", ex);
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        Timestamp registeredAt = resultSet.getTimestamp("registered_at");
        LocalDateTime registered = registeredAt != null ? registeredAt.toLocalDateTime() : LocalDateTime.now();
        return new User(
                resultSet.getInt("user_id"),
                resultSet.getString("full_name"),
                resultSet.getString("email"),
                resultSet.getString("phone"),
                resultSet.getString("id_proof"),
                registered
        );
    }
}
