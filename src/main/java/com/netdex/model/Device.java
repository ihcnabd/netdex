// src/main/java/com/netdex/model/Device.java
package com.netdex.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * One piece of network equipment: a row of the {@code devices} table as a Java object.
 *
 * <p>This is a <b>POJO / JavaBean</b> (the "M" of MVC): private fields, a public no-argument
 * constructor, and getters/setters. It knows nothing about HTTP or SQL. The DAO fills it
 * from the database, the service checks it, and the JSP pages read it with EL
 * ({@code ${device.name}} calls {@link #getName()}).</p>
 *
 * <p>Optional columns (they allow NULL in MySQL) use types that can be {@code null}:
 * {@code Integer} instead of {@code int}, {@code LocalDate} for dates.</p>
 */
public class Device implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private int id;                       // id            INT AUTO_INCREMENT PRIMARY KEY
    private String name;                  // name          VARCHAR(100) NOT NULL
    private DeviceType deviceType;        // device_type   ENUM(...) NOT NULL
    private String ipAddress;             // ip_address    VARCHAR(45) NOT NULL (IPv4 or IPv6)
    private String macAddress;            // mac_address   CHAR(17) NOT NULL UNIQUE, stored as AA:BB:CC:DD:EE:FF
    private String vendor;                // vendor        VARCHAR(100), optional
    private String serialNumber;          // serial_number VARCHAR(60), optional
    private String location;              // location      VARCHAR(100), optional
    private Integer portCount;            // port_count    INT, optional (null = unknown)
    private DeviceStatus status;          // status        ENUM(...) NOT NULL DEFAULT 'ACTIVE'
    private LocalDate purchaseDate;       // purchase_date DATE, optional
    private LocalDate warrantyExpiry;     // warranty_expiry DATE, optional
    private String contactEmail;          // contact_email VARCHAR(120), optional
    private String notes;                 // notes         TEXT, optional
    private LocalDateTime createdAt;      // created_at    set by MySQL on INSERT
    private LocalDateTime updatedAt;      // updated_at    refreshed by MySQL on every UPDATE

    public Device() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public DeviceType getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(DeviceType deviceType) {
        this.deviceType = deviceType;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }

    public String getVendor() {
        return vendor;
    }

    public void setVendor(String vendor) {
        this.vendor = vendor;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getPortCount() {
        return portCount;
    }

    public void setPortCount(Integer portCount) {
        this.portCount = portCount;
    }

    public DeviceStatus getStatus() {
        return status;
    }

    public void setStatus(DeviceStatus status) {
        this.status = status;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public LocalDate getWarrantyExpiry() {
        return warrantyExpiry;
    }

    public void setWarrantyExpiry(LocalDate warrantyExpiry) {
        this.warrantyExpiry = warrantyExpiry;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /** Read-only helper for the pages: {@code ${device.createdAtText}} → "2026-12-09 15:27". */
    public String getCreatedAtText() {
        return createdAt == null ? "" : createdAt.format(DATE_TIME);
    }

    /** Same for the last update time. */
    public String getUpdatedAtText() {
        return updatedAt == null ? "" : updatedAt.format(DATE_TIME);
    }

    /** True when a warranty date exists and is already in the past (used to highlight it in the pages). */
    public boolean isWarrantyExpired() {
        return warrantyExpiry != null && warrantyExpiry.isBefore(LocalDate.now());
    }
}
