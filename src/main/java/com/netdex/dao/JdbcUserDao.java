// src/main/java/com/netdex/dao/JdbcUserDao.java
package com.netdex.dao;

import com.netdex.model.User;
import com.netdex.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

/**
 * The JDBC implementation of {@link UserDao}: the only class that writes SQL for users.
 *
 * <p>Same rules as {@code JdbcDeviceDao}: connections from the pool, try-with-resources to close
 * everything, {@code ?} placeholders for every value (no SQL injection), and SQLException wrapped
 * in {@link DataAccessException}.</p>
 */
public class JdbcUserDao implements UserDao {

    // SQL kept in constants: easy to read and review in one place.

    private static final String FIND_BY_USERNAME =
            "SELECT id, username, email, password_hash, created_at FROM users WHERE username = ?";
    private static final String EXISTS_BY_USERNAME =
            "SELECT 1 FROM users WHERE username = ? LIMIT 1";
    private static final String EXISTS_BY_EMAIL =
            "SELECT 1 FROM users WHERE email = ? LIMIT 1";
    private static final String INSERT =
            "INSERT INTO users (username, email, password_hash) VALUES (?, ?, ?)";

    @Override
    public Optional<User> findByUsername(String username) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(FIND_BY_USERNAME)) {
            ps.setString(1, username);   // fills the first ?: sent separately from the SQL, so it's only data
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {           // a row exists → this username is registered
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot find user by username", e);
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        return exists(EXISTS_BY_USERNAME, username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return exists(EXISTS_BY_EMAIL, email);
    }

    @Override
    public int insert(User user) {
        // RETURN_GENERATED_KEYS: ask MySQL for the id it creates with AUTO_INCREMENT
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.executeUpdate();            // executeUpdate for INSERT/UPDATE/DELETE, executeQuery for SELECT
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                user.setId(id);
                return id;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot insert user", e);
        }
    }

    /** Shared by existsByUsername/existsByEmail: true if the SELECT returns at least one row. */
    private boolean exists(String sql, String value) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot check if user exists", e);
        }
    }

    /** Turns the current row into a User object (the table world → the object world). */
    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return user;
    }
}
