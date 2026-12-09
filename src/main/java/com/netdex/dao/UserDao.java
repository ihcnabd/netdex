// src/main/java/com/netdex/dao/UserDao.java
package com.netdex.dao;

import com.netdex.model.User;

import java.util.Optional;

public interface UserDao {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    int insert(User user);
}
