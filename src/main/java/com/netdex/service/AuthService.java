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

/**
 * The business rules for accounts: registration checks and login (the <b>service layer</b>).
 *
 * <p>Passwords are never stored: only a <b>BCrypt hash</b>. A hash is a one-way fingerprint; at login
 * we hash what was typed and compare. BCrypt adds a random <b>salt</b> (same password → different
 * hashes) and is slow on purpose (cost 12 = 2^12 rounds), which makes guessing millions of
 * passwords impractical if the table ever leaks.</p>
 */
public class AuthService {

    // Username: 3 to 50 of letters, digits, dot, dash, underscore (matches VARCHAR(50)).

    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9._-]{3,50}$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final int PASSWORD_MIN = 8;
    private static final int PASSWORD_MAX = 72;   // BCrypt only reads the first 72 bytes
    private static final int BCRYPT_COST = 12;

    // Used when the username doesn't exist, so a failed login always takes the same time.
    private static final String DUMMY_HASH = BCrypt.hashpw("not-a-real-password", BCrypt.gensalt(BCRYPT_COST));

    private final UserDao userDao;

    /** Dependency injection: the service receives its DAO (an interface) instead of creating it. */
    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * Checks the registration form and creates the account.
     * Collects ALL errors (one per field) and throws them together, so the form can show each under its field.
     */
    public User register(String username, String email, String password, String confirmPassword) {
        // Clean the input: missing fields become "", spaces trimmed, emails compared in lowercase.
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

        // Hash with a fresh random salt; the result (60 chars) contains algorithm, cost, salt and hash.
        String hash = BCrypt.hashpw(password, BCrypt.gensalt(BCRYPT_COST));
        User user = new User(username, email, hash);
        userDao.insert(user);
        return user;
    }

    /**
     * Checks a username and password.
     *
     * @return the user (without its hash) if they match, otherwise empty. There's ONE failure case on
     *         purpose: the caller can't tell "unknown user" from "wrong password", and neither can an attacker.
     */
    public Optional<User> login(String username, String password) {
        username = username == null ? "" : username.trim();
        password = password == null ? "" : password;

        if (username.isEmpty() || password.isEmpty() || password.length() > PASSWORD_MAX) {
            return Optional.empty();
        }

        Optional<User> found = userDao.findByUsername(username);
        // Unknown user → check against a dummy hash anyway, so both failures take the same time
        // (otherwise response times would reveal which usernames exist: a "timing attack").
        String hash = found.map(User::getPasswordHash).orElse(DUMMY_HASH);
        // checkpw reads the salt inside the stored hash, hashes the typed password with it, and compares.
        boolean matches = BCrypt.checkpw(password, hash);

        if (found.isEmpty() || !matches) {
            return Optional.empty();
        }

        User user = found.get();
        user.setPasswordHash(null);   // the hash never travels further than the service (not into the session)
        return Optional.of(user);
    }
}
