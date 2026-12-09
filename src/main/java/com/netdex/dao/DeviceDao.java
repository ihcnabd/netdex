// src/main/java/com/netdex/dao/DeviceDao.java
package com.netdex.dao;

import com.netdex.model.Device;
import com.netdex.model.DeviceFilter;

import java.util.List;
import java.util.Optional;

/**
 * Everything netdex can do with devices in storage. <b>DAO pattern</b>: this interface says
 * WHAT is possible; {@link JdbcDeviceDao} says HOW, with SQL. The service only knows this
 * interface, so the storage could change without touching the service or the controllers.
 */
public interface DeviceDao {

    /** One page of devices matching the filter, sorted by name. */
    List<Device> search(DeviceFilter filter, int offset, int limit);

    /** How many devices match the filter in total (for pagination). */
    long count(DeviceFilter filter);

    /** The device with this id, or an empty Optional if it doesn't exist. */
    Optional<Device> findById(int id);

    /** True if another device already uses this MAC address. {@code excludeId} skips the device being edited. */
    boolean existsByMac(String macAddress, int excludeId);

    /** Saves a new device and returns the id MySQL generated for it. */
    int insert(Device device);

    /** Saves changes to an existing device. Returns false if no row had that id. */
    boolean update(Device device);

    /** Deletes a device. Returns false if no row had that id. */
    boolean delete(int id);
}
