// src/main/java/com/netdex/model/DeviceType.java
package com.netdex.model;

/**
 * The kinds of network equipment netdex can store.
 *
 * <p>An {@code enum} is a fixed list of allowed values. It mirrors the MySQL column
 * {@code devices.device_type ENUM('ROUTER','SWITCH',...)}: the database refuses any other
 * value, and Java does too, so the two always agree.</p>
 */
public enum DeviceType {

    ROUTER("Router"),
    SWITCH("Switch"),
    FIREWALL("Firewall"),
    SERVER("Server"),
    ACCESS_POINT("Access point"),
    OTHER("Other");

    /** Human-readable name shown in the pages (the constant name is what goes to the database). */
    private final String label;

    DeviceType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Converts text from a form or a URL into a DeviceType.
     *
     * @return the matching type, or {@code null} if the text is empty or not a valid type
     *         (never throws, so bad input can't crash a page)
     */
    public static DeviceType fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return valueOf(value.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
