package com.ecocycle.dao;

import com.ecocycle.db.DBConnection;
import com.ecocycle.model.User;
import com.ecocycle.util.PasswordUtil;

import java.sql.*;

/**
 * Data access for the users table: registration and authentication.
 */
public class UserDAO {

    /** Returns true if the e-mail is already registered. */
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Registers a new citizen. Returns the generated user id. */
    public int registerCitizen(String name, String email, String plainPassword,
                                String phone, String address) throws SQLException {
        String sql = "INSERT INTO users (name, email, password, phone, address, role) " +
                "VALUES (?, ?, ?, ?, ?, 'CITIZEN')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, PasswordUtil.hash(plainPassword));
            ps.setString(4, phone);
            ps.setString(5, address);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to register user, no id returned.");
    }

    /**
     * Validates credentials. Returns the matching User on success, or null
     * if the e-mail/password combination is invalid.
     */
    public User authenticate(String email, String plainPassword) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, PasswordUtil.hash(plainPassword));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setPhone(rs.getString("phone"));
        u.setAddress(rs.getString("address"));
        u.setRole(rs.getString("role"));
        return u;
    }
}
