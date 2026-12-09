// src/main/java/com/netdex/model/User.java
package com.netdex.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * An account of the application: one row of the {@code users} table as a Java object (POJO).
 *
 * <p>It holds {@code passwordHash}, never a password. After login the hash is removed and the
 * object is stored in the session. {@link Serializable} lets Tomcat save sessions to disk when it
 * restarts, so users stay logged in.</p>
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String username;
    private String email;
    private String passwordHash;
    private LocalDateTime createdAt;

    public User() {
    }

    public User(String username, String email, String passwordHash) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
