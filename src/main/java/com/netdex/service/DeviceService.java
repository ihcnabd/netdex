// src/main/java/com/netdex/service/DeviceService.java
package com.netdex.service;

import com.netdex.dao.DeviceDao;
import com.netdex.model.Device;
import com.netdex.model.DeviceFilter;
import com.netdex.model.DeviceStatus;
import com.netdex.model.DeviceType;
import com.netdex.model.PageResult;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * The business rules for devices (the <b>service layer</b>).
 *
 * <p>Controllers call this class; it validates and cleans the input, applies the rules of the
 * domain (a MAC address is unique, a warranty can't end before the purchase...), and only then
 * asks the DAO to read or write. It never touches HTTP (no request/response) and never writes SQL.
 * That separation is what lets the same rules serve the web pages today and the REST API later.</p>
 */
public class DeviceService {

    /** Devices shown per page on the list. */
    public static final int PAGE_SIZE = 10;

    // IPv4: four numbers 0-255 separated by dots. Each part: 250-255 | 200-249 | 100-199 | 10-99 | 0-9.
    private static final Pattern IPV4 = Pattern.compile(
            "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$");
    // Characters allowed in an IPv6 address (hex digits, colons, and dots for the IPv4-mapped form).
    private static final Pattern IPV6_CHARS = Pattern.compile("^[0-9A-Fa-f:.]+$");
    // A MAC address once separators are removed: exactly 12 hexadecimal digits.
    private static final Pattern MAC_HEX = Pattern.compile("^[0-9A-Fa-f]{12}$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private static final int MAX_PORTS = 4096;

    private final DeviceDao deviceDao;

    /** Dependency injection: the service receives its DAO (an interface) instead of creating it. */
    public DeviceService(DeviceDao deviceDao) {
        this.deviceDao = deviceDao;
    }

    // ------------------------------------------------------------------ read

    /**
     * One page of devices for the list, after search and filters.
     * If the requested page is past the end (e.g. page 9 of 3), the last page is returned instead.
     */
    public PageResult<Device> search(DeviceFilter filter) {
        long total = deviceDao.count(filter);
        int totalPages = (int) Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
        int page = Math.min(filter.getPage(), totalPages);
        int offset = (page - 1) * PAGE_SIZE;                 // page 1 → skip 0, page 2 → skip 10...
        List<Device> items = deviceDao.search(filter, offset, PAGE_SIZE);
        return new PageResult<>(items, page, PAGE_SIZE, total);
    }

    public Optional<Device> findById(int id) {
        return deviceDao.findById(id);
    }

    /** Total number of devices (shown on the home page). */
    public long countAll() {
        return deviceDao.count(new DeviceFilter());
    }

    // ------------------------------------------------------------------ write

    /** Validates the form, then saves a new device. Throws {@link ValidationException} if anything is wrong. */
    public Device create(DeviceForm form) {
        Device device = validate(form, 0);
        deviceDao.insert(device);
        return device;
    }

    /**
     * Validates the form, then saves it over device {@code id}.
     *
     * @return false if the device doesn't exist (anymore)
     */
    public boolean update(int id, DeviceForm form) {
        Device device = validate(form, id);
        device.setId(id);
        return deviceDao.update(device);
    }

    public boolean delete(int id) {
        return deviceDao.delete(id);
    }

    // ------------------------------------------------------------------ validation

    /**
     * Checks every field, collecting one message per wrong field (not just the first one), and
     * returns a clean Device. {@code currentId} is the device being edited (0 when creating),
     * so its own MAC address doesn't count as a duplicate.
     */
    private Device validate(DeviceForm form, int currentId) {
        Map<String, String> errors = new LinkedHashMap<>();
        Device d = new Device();

        // Name: required text, at most 100 characters (VARCHAR(100)).
        String name = form.getName().trim();
        if (name.isEmpty() || name.length() > 100) {
            errors.put("name", "Required, at most 100 characters.");
        }
        d.setName(name);

        // Type: must be one of the enum values (a choice list in the form).
        DeviceType type = DeviceType.fromString(form.getDeviceType());
        if (type == null) {
            errors.put("deviceType", "Choose a device type.");
        }
        d.setDeviceType(type);

        // IP address: IPv4 or IPv6.
        String ip = form.getIpAddress().trim();
        if (!isValidIp(ip)) {
            errors.put("ipAddress", "Enter a valid IPv4 (e.g. 192.168.1.10) or IPv6 address.");
        }
        d.setIpAddress(ip);

        // MAC address: accepts AA:BB:CC:DD:EE:FF, AA-BB-..., AABB.CCDD.EEFF or AABBCCDDEEFF,
        // stores the single standard form AA:BB:CC:DD:EE:FF, and must not belong to another device.
        String mac = normalizeMac(form.getMacAddress());
        if (mac == null) {
            errors.put("macAddress", "Enter a valid MAC address (e.g. 00:1A:2B:3C:4D:5E).");
        } else if (deviceDao.existsByMac(mac, currentId)) {
            errors.put("macAddress", "Another device already has this MAC address.");
        }
        d.setMacAddress(mac == null ? form.getMacAddress().trim() : mac);

        // Optional text fields: only a maximum length (the column sizes).
        d.setVendor(optionalText(form.getVendor(), 100, "vendor", errors));
        d.setSerialNumber(optionalText(form.getSerialNumber(), 60, "serialNumber", errors));
        d.setLocation(optionalText(form.getLocation(), 100, "location", errors));

        // Port count: optional whole number between 0 and MAX_PORTS.
        String ports = form.getPortCount().trim();
        if (!ports.isEmpty()) {
            try {
                int n = Integer.parseInt(ports);
                if (n < 0 || n > MAX_PORTS) {
                    errors.put("portCount", "Between 0 and " + MAX_PORTS + ".");
                } else {
                    d.setPortCount(n);
                }
            } catch (NumberFormatException e) {
                errors.put("portCount", "Enter a whole number.");
            }
        }

        // Status: one of the enum values; defaults to ACTIVE in the form.
        DeviceStatus status = DeviceStatus.fromString(form.getStatus());
        if (status == null) {
            errors.put("status", "Choose a status.");
        }
        d.setStatus(status);

        // Dates: optional, format yyyy-MM-dd (what <input type="date"> sends).
        LocalDate purchase = optionalDate(form.getPurchaseDate(), "purchaseDate", errors);
        LocalDate warranty = optionalDate(form.getWarrantyExpiry(), "warrantyExpiry", errors);
        if (purchase != null && purchase.isAfter(LocalDate.now())) {
            errors.put("purchaseDate", "The purchase date can't be in the future.");
        }
        if (purchase != null && warranty != null && warranty.isBefore(purchase)) {
            errors.put("warrantyExpiry", "The warranty can't end before the purchase date.");
        }
        d.setPurchaseDate(purchase);
        d.setWarrantyExpiry(warranty);

        // Contact email: optional, same shape check as registration, stored in lowercase.
        String email = form.getContactEmail().trim().toLowerCase(Locale.ROOT);
        if (!email.isEmpty() && (email.length() > 120 || !EMAIL.matcher(email).matches())) {
            errors.put("contactEmail", "Enter a valid email address.");
        }
        d.setContactEmail(email.isEmpty() ? null : email);

        // Notes: optional long text.
        d.setNotes(optionalText(form.getNotes(), 2000, "notes", errors));

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        return d;
    }

    /** True for a valid IPv4 or IPv6 address written as numbers (never does a DNS lookup). */
    static boolean isValidIp(String ip) {
        if (ip.isEmpty() || ip.length() > 45) {
            return false;
        }
        if (IPV4.matcher(ip).matches()) {
            return true;
        }
        // Only text with a ':' and nothing but hex digits, ':' and '.' reaches InetAddress. Java treats
        // anything containing ':' as an IPv6 literal: it parses it and never resolves a name over DNS.
        if (ip.contains(":") && IPV6_CHARS.matcher(ip).matches()) {
            try {
                InetAddress.getByName(ip);       // throws if it isn't a valid IPv6 address
                return true;
            } catch (UnknownHostException e) {
                return false;
            }
        }
        return false;
    }

    /** Returns the MAC as AA:BB:CC:DD:EE:FF, or null if it isn't 12 hex digits once separators are removed. */
    static String normalizeMac(String raw) {
        if (raw == null) {
            return null;
        }
        String hex = raw.trim().replaceAll("[:\\-.\\s]", "");
        if (!MAC_HEX.matcher(hex).matches()) {
            return null;
        }
        hex = hex.toUpperCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(17);
        for (int i = 0; i < 12; i += 2) {
            if (i > 0) {
                sb.append(':');
            }
            sb.append(hex, i, i + 2);
        }
        return sb.toString();
    }

    /** Trims an optional text; empty becomes null (stored as SQL NULL); too long adds an error. */
    private static String optionalText(String raw, int max, String field, Map<String, String> errors) {
        String value = raw.trim();
        if (value.length() > max) {
            errors.put(field, "At most " + max + " characters.");
        }
        return value.isEmpty() ? null : value;
    }

    /** Parses an optional yyyy-MM-dd date; empty becomes null; a wrong format adds an error. */
    private static LocalDate optionalDate(String raw, String field, Map<String, String> errors) {
        String value = raw.trim();
        if (value.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            errors.put(field, "Use the format YYYY-MM-DD.");
            return null;
        }
    }
}
