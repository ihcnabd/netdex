// src/main/java/com/netdex/model/DeviceStatus.java
package com.netdex.model;

/**
 * The life-cycle state of a device. Mirrors {@code devices.status ENUM('ACTIVE','INACTIVE','MAINTENANCE')}.
 */
public enum DeviceStatus {

    ACTIVE("Active"),
    INACTIVE("Inactive"),
    MAINTENANCE("Maintenance");

    private final String label;

    DeviceStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Same idea as {@link DeviceType#fromString}: {@code null} for empty or unknown text, never an exception. */
    public static DeviceStatus fromString(String value) {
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
