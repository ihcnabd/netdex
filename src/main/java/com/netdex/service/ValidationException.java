// src/main/java/com/netdex/service/ValidationException.java
package com.netdex.service;

import java.util.Collections;
import java.util.Map;

/**
 * "The input is wrong." Thrown by services, caught by controllers, which show the form again.
 * Carries one message per field ({@code "macAddress" → "Enter a valid MAC address"}) so the page can
 * show each message under its own field.
 */
public class ValidationException extends RuntimeException {

    private final Map<String, String> errors;

    public ValidationException(Map<String, String> errors) {
        super("Invalid input: " + errors);
        this.errors = Collections.unmodifiableMap(errors);
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
