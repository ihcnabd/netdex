// src/main/java/com/netdex/dao/JdbcDeviceDao.java
package com.netdex.dao;

import com.netdex.model.Device;
import com.netdex.model.DeviceFilter;
import com.netdex.model.DeviceStatus;
import com.netdex.model.DeviceType;
import com.netdex.util.Database;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The JDBC implementation of {@link DeviceDao}: the ONLY class that writes SQL for devices.
 *
 * <p>Rules followed in every method:</p>
 * <ul>
 *   <li>Connections come from the HikariCP pool ({@link Database#getConnection()}).</li>
 *   <li>try-with-resources closes the ResultSet, the statement and the connection (which returns
 *       it to the pool), even when an error happens.</li>
 *   <li>Every value goes through a {@code ?} placeholder of a {@link PreparedStatement}: user input
 *       is never glued into the SQL text, so SQL injection is impossible.</li>
 *   <li>{@link SQLException} is wrapped in {@link DataAccessException} so the layers above don't
 *       depend on JDBC.</li>
 * </ul>
 */
public class JdbcDeviceDao implements DeviceDao {

    /** All columns, in one place, so every SELECT reads the same set. */
    private static final String COLUMNS =
            "id, name, device_type, ip_address, mac_address, vendor, serial_number, location, port_count, "
                    + "status, purchase_date, warranty_expiry, contact_email, notes, created_at, updated_at";

    private static final String FIND_BY_ID = "SELECT " + COLUMNS + " FROM devices WHERE id = ?";

    private static final String EXISTS_BY_MAC = "SELECT 1 FROM devices WHERE mac_address = ? AND id <> ? LIMIT 1";

    private static final String INSERT =
            "INSERT INTO devices (name, device_type, ip_address, mac_address, vendor, serial_number, location, "
                    + "port_count, status, purchase_date, warranty_expiry, contact_email, notes) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE =
            "UPDATE devices SET name = ?, device_type = ?, ip_address = ?, mac_address = ?, vendor = ?, "
                    + "serial_number = ?, location = ?, port_count = ?, status = ?, purchase_date = ?, "
                    + "warranty_expiry = ?, contact_email = ?, notes = ? WHERE id = ?";

    private static final String DELETE = "DELETE FROM devices WHERE id = ?";

    @Override
    public List<Device> search(DeviceFilter filter, int offset, int limit) {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT " + COLUMNS + " FROM devices" + buildWhere(filter, params)
                + " ORDER BY name ASC, id ASC LIMIT ? OFFSET ?";
        params.add(limit);
        params.add(offset);

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<Device> devices = new ArrayList<>();
                while (rs.next()) {                 // one Device object per row
                    devices.add(mapRow(rs));
                }
                return devices;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot search devices", e);
        }
    }

    @Override
    public long count(DeviceFilter filter) {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM devices" + buildWhere(filter, params);

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();                          // COUNT(*) always returns exactly one row
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot count devices", e);
        }
    }

    @Override
    public Optional<Device> findById(int id) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot find device " + id, e);
        }
    }

    @Override
    public boolean existsByMac(String macAddress, int excludeId) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(EXISTS_BY_MAC)) {
            ps.setString(1, macAddress);
            ps.setInt(2, excludeId);                // 0 when creating: no device has id 0
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot check MAC address", e);
        }
    }

    @Override
    public int insert(Device device) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            bindDevice(ps, device);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {   // the id MySQL just created
                keys.next();
                int id = keys.getInt(1);
                device.setId(id);
                return id;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot insert device", e);
        }
    }

    @Override
    public boolean update(Device device) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE)) {
            bindDevice(ps, device);                 // fills ?1 to ?13
            ps.setInt(14, device.getId());          // the WHERE id = ?
            return ps.executeUpdate() > 0;          // number of rows changed
        } catch (SQLException e) {
            throw new DataAccessException("Cannot update device " + device.getId(), e);
        }
    }

    @Override
    public boolean delete(int id) {
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Cannot delete device " + id, e);
        }
    }

    // ------------------------------------------------------------------ helpers

    /**
     * Builds the WHERE part of the query from the filter.
     *
     * <p>The SQL text only ever contains fixed column names and {@code ?} placeholders; the values
     * typed by the user go into {@code params}, which {@link #bind} passes to MySQL separately.
     * So even a search like {@code ' OR 1=1 --} is just searched for as text.</p>
     */
    private String buildWhere(DeviceFilter filter, List<Object> params) {
        List<String> conditions = new ArrayList<>();

        if (!filter.getQuery().isEmpty()) {
            // %text% = "contains". The user's own % and _ are escaped so they match literally.
            String like = "%" + escapeLike(filter.getQuery()) + "%";
            conditions.add("(name LIKE ? OR ip_address LIKE ? OR mac_address LIKE ? OR location LIKE ? "
                    + "OR vendor LIKE ? OR serial_number LIKE ?)");
            for (int i = 0; i < 6; i++) {
                params.add(like);
            }
        }
        if (filter.getType() != null) {
            conditions.add("device_type = ?");
            params.add(filter.getType().name());
        }
        if (filter.getStatus() != null) {
            conditions.add("status = ?");
            params.add(filter.getStatus().name());
        }
        return conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
    }

    /** In LIKE, % means "anything" and _ means "one character": escape them (and the escape char itself). */
    private static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    /** Fills the placeholders in order: ?1 gets params[0], ?2 gets params[1], ... */
    private static void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    /** Fills the 13 data placeholders shared by INSERT and UPDATE, in column order. */
    private static void bindDevice(PreparedStatement ps, Device d) throws SQLException {
        ps.setString(1, d.getName());
        ps.setString(2, d.getDeviceType().name());      // enum → its constant name, e.g. "SWITCH"
        ps.setString(3, d.getIpAddress());
        ps.setString(4, d.getMacAddress());
        setNullableString(ps, 5, d.getVendor());
        setNullableString(ps, 6, d.getSerialNumber());
        setNullableString(ps, 7, d.getLocation());
        if (d.getPortCount() == null) {
            ps.setNull(8, Types.INTEGER);                // optional number → SQL NULL
        } else {
            ps.setInt(8, d.getPortCount());
        }
        ps.setString(9, d.getStatus().name());
        setNullableDate(ps, 10, d.getPurchaseDate());
        setNullableDate(ps, 11, d.getWarrantyExpiry());
        setNullableString(ps, 12, d.getContactEmail());
        setNullableString(ps, 13, d.getNotes());
    }

    private static void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.isEmpty()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }

    private static void setNullableDate(PreparedStatement ps, int index, LocalDate value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(value));      // java.time.LocalDate → java.sql.Date
        }
    }

    /** Turns the current row of the ResultSet into a Device (the table world → the object world). */
    private static Device mapRow(ResultSet rs) throws SQLException {
        Device d = new Device();
        d.setId(rs.getInt("id"));
        d.setName(rs.getString("name"));
        d.setDeviceType(DeviceType.fromString(rs.getString("device_type")));
        d.setIpAddress(rs.getString("ip_address"));
        d.setMacAddress(rs.getString("mac_address"));
        d.setVendor(rs.getString("vendor"));
        d.setSerialNumber(rs.getString("serial_number"));
        d.setLocation(rs.getString("location"));
        int ports = rs.getInt("port_count");
        d.setPortCount(rs.wasNull() ? null : ports);    // getInt returns 0 for NULL: wasNull() tells them apart
        d.setStatus(DeviceStatus.fromString(rs.getString("status")));
        Date purchase = rs.getDate("purchase_date");
        d.setPurchaseDate(purchase == null ? null : purchase.toLocalDate());
        Date warranty = rs.getDate("warranty_expiry");
        d.setWarrantyExpiry(warranty == null ? null : warranty.toLocalDate());
        d.setContactEmail(rs.getString("contact_email"));
        d.setNotes(rs.getString("notes"));
        Timestamp created = rs.getTimestamp("created_at");
        d.setCreatedAt(created == null ? null : created.toLocalDateTime());
        Timestamp updated = rs.getTimestamp("updated_at");
        d.setUpdatedAt(updated == null ? null : updated.toLocalDateTime());
        return d;
    }
}
