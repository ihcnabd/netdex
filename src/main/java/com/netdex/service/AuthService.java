// src/main/java/com/netdex/service/AuthService.java
package com.netdex.service;

import com.netdex.dao.UserDao;
import com.netdex.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

public class AuthService {

    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9._-]{3,50}$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final int PASSWORD_MIN = 8;
    private static final int PASSWORD_MAX = 72;
    private static final int BCRYPT_COST = 12;

    // Used when the username doesn't exist, so a failed login always takes the same time.
    private static final String DUMMY_HASH = BCrypt.hashpw("not-a-real-password", BCrypt.gensalt(BCRYPT_COST));

    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User register(String username, String email, String password, String confirmPassword) {
        username = username == null ? "" : username.trim();
        email = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        password = password == null ? "" : password;
        confirmPassword = confirmPassword == null ? "" : confirmPassword;

        Map<String, String> errors = new LinkedHashMap<>();

        if (!USERNAME.matcher(username).matches()) {
            errors.put("username", "3 to 50 characters: letters, digits, dot, dash or underscore.");
        } else if (userDao.existsByUsername(username)) {
            errors.put("username", "This username is already taken.");
        }

        if (email.length() > 120 || !EMAIL.matcher(email).matches()) {
            errors.put("email", "Enter a valid email address.");
        } else if (userDao.existsByEmail(email)) {
            errors.put("email", "This email is already used by another account.");
        }

        if (password.length() < PASSWORD_MIN || password.length() > PASSWORD_MAX) {
            errors.put("password", "The password must be 8 to 72 characters long.");
        } else if (!password.equals(confirmPassword)) {
            errors.put("confirmPassword", "The two passwords do not match.");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        String hash = BCrypt.hashpw(password, BCrypt.gensalt(BCRYPT_COST));
        User user = new User(username, email, hash);
        userDao.insert(user);
        return user;
    }

    public Optional<User> login(String username, String password) {
        username = username == null ? "" : username.trim();
        password = password == null ? "" : password;

        if (username.isEmpty() || password.isEmpty() || password.length() > PASSWORD_MAX) {
            return Optional.empty();
        }

        Optional<User> found = userDao.findByUsername(username);
        String hash = found.map(User::getPasswordHash).orElse(DUMMY_HASH);
        boolean matches = BCrypt.checkpw(password, hash);

        if (found.isEmpty() || !matches) {
            return Optional.empty();
        }

        User user = found.get();
        user.setPasswordHash(null);
        return Optional.of(user);
    }
}
