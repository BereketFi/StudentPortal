package com.university.portal.studentportal.database;

import com.university.portal.studentportal.models.User;
import com.university.portal.studentportal.security.PasswordUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    /**
     * Authenticate user by username and plain password.
     * Returns a User object if authentication succeeds, otherwise null.
     */
    public User authenticate(String username, String plainPassword) {
        String sql = "SELECT user_id, username, password_hash, role FROM users WHERE username = ? LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (PasswordUtils.verify(plainPassword, storedHash)) {
                        int userId = rs.getInt("user_id");
                        String role = rs.getString("role");
                        return new User(userId, username, role);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Checks whether a username already exists.
     */
    public boolean existsUsername(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
