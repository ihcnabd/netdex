// src/main/java/com/netdex/service/DeviceForm.java
package com.netdex.service;

import com.netdex.model.Device;

/**
 * The device form exactly as the user typed it: every field is a raw {@code String}.
 *
 * <p>Why not use {@link Device} directly? A Device holds clean, typed data (an {@code Integer}
 * port count, a {@code LocalDate}). The form must also be able to hold <i>wrong</i> input, like
 * "abc" in the port count, so the page can show it back with an error message. This "form object"
 * (also called a DTO, Data Transfer Object) carries the raw text from the controller to the
 * service; the service checks it and only then builds a real Device.</p>
 *
 * <p>The field names match the {@code name="..."} attributes of the HTML inputs in
 * {@code devices/form.jsp}.</p>
 */
public class DeviceForm {

    private String name = "";
    private String deviceType = "";
    private String ipAddress = "";
    private String macAddress = "";
    private String vendor = "";
    private String serialNumber = "";
    private String location = "";
    private String portCount = "";
    private String status = "ACTIVE";
    private String purchaseDate = "";
    private String warrantyExpiry = "";
    private String contactEmail = "";
    private String notes = "";

    /** Pre-fills the form from an existing device (used by the edit page). */
    public static DeviceForm fromDevice(Device d) {
        DeviceForm f = new DeviceForm();
        f.name = d.getName();
        f.deviceType = d.getDeviceType() == null ? "" : d.getDeviceType().name();
        f.ipAddress = d.getIpAddress();
        f.macAddress = d.getMacAddress();
        f.vendor = nullToEmpty(d.getVendor());
        f.serialNumber = nullToEmpty(d.getSerialNumber());
        f.location = nullToEmpty(d.getLocation());
        f.portCount = d.getPortCount() == null ? "" : d.getPortCount().toString();
        f.status = d.getStatus() == null ? "ACTIVE" : d.getStatus().name();
        f.purchaseDate = d.getPurchaseDate() == null ? "" : d.getPurchaseDate().toString();   // yyyy-MM-dd
        f.warrantyExpiry = d.getWarrantyExpiry() == null ? "" : d.getWarrantyExpiry().toString();
        f.contactEmail = nullToEmpty(d.getContactEmail());
        f.notes = nullToEmpty(d.getNotes());
        return f;
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    /** Request parameters can be null (field missing): store "" instead so later code never sees null. */
    private static String clean(String s) {
        return s == null ? "" : s;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = clean(name);
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = clean(deviceType);
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = clean(ipAddress);
    }

    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = clean(macAddress);
    }

    public String getVendor() {
        return vendor;
    }

    public void setVendor(String vendor) {
        this.vendor = clean(vendor);
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = clean(serialNumber);
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = clean(location);
    }

    public String getPortCount() {
        return portCount;
    }

    public void setPortCount(String portCount) {
        this.portCount = clean(portCount);
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = clean(status);
    }

    public String getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(String purchaseDate) {
        this.purchaseDate = clean(purchaseDate);
    }

    public String getWarrantyExpiry() {
        return warrantyExpiry;
    }

    public void setWarrantyExpiry(String warrantyExpiry) {
        this.warrantyExpiry = clean(warrantyExpiry);
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = clean(contactEmail);
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = clean(notes);
    }
}
