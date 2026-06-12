package com.masi.smarthome.memento;

import com.masi.smarthome.device.DeviceSnapshot;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public final class SmartHomeMemento {

    private final String snapshotId;
    private final String label;
    private final LocalDateTime createdAt;
    private final Map<String, DeviceSnapshot> snapshots;

    public SmartHomeMemento(String label, Map<String, DeviceSnapshot> snapshots) {
        this.snapshotId = UUID.randomUUID().toString();
        this.label = label;
        this.createdAt = LocalDateTime.now();
        this.snapshots = Collections.unmodifiableMap(new LinkedHashMap<String, DeviceSnapshot>(snapshots));
    }

    public String getSnapshotId() {
        return snapshotId;
    }

    public String getLabel() {
        return label;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Map<String, DeviceSnapshot> getSnapshots() {
        return snapshots;
    }
}
