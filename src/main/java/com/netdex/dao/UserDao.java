// src/main/java/com/netdex/dao/UserDao.java
package com.netdex.dao;

import com.netdex.model.User;

import java.util.Optional;

/**
 * What netdex can do with accounts in storage (DAO pattern: the interface says WHAT,
 * {@link JdbcUserDao} says HOW). {@code AuthService} depends only on this interface.
 */
public interface UserDao {

    /** The user with this username, or empty. Optional forces the caller to handle "not found". */

    Optional<User> findByUsername(String username);

    /** Used to refuse duplicates with a clear message before MySQL's UNIQUE constraint would. */
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    /** Saves the user and returns the id MySQL generated. */
    int insert(User user);
}
