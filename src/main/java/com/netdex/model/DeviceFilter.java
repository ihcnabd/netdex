// src/main/java/com/netdex/model/DeviceFilter.java
package com.netdex.model;

/**
 * What the user asked for on the device list: a search text, optional filters, and a page number.
 *
 * <p>The controller builds it from the URL ({@code /devices?q=core&type=SWITCH&status=ACTIVE&page=2}),
 * the service passes it to the DAO, and the DAO turns it into a SQL {@code WHERE} clause.
 * Grouping these values in one object keeps method signatures short and makes it easy to add
 * a new filter later without changing every method.</p>
 */
public class DeviceFilter {

    private String query = "";          // free text, matched against name, IP, MAC, location, vendor, serial
    private DeviceType type;            // null = all types
    private DeviceStatus status;        // null = all statuses
    private int page = 1;               // 1-based page number

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query == null ? "" : query.trim();
    }

    public DeviceType getType() {
        return type;
    }

    public void setType(DeviceType type) {
        this.type = type;
    }

    public DeviceStatus getStatus() {
        return status;
    }

    public void setStatus(DeviceStatus status) {
        this.status = status;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = Math.max(1, page);
    }

    /** True when at least one filter is active (the page uses it to show a "Clear filters" link). */
    public boolean isActive() {
        return !query.isEmpty() || type != null || status != null;
    }
}
