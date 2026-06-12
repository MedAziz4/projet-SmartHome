package com.masi.smarthome.device;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DeviceSnapshot {

    private final String deviceId;
    private final String deviceType;
    private final Map<String, String> attributes;

    public DeviceSnapshot(String deviceId, String deviceType, Map<String, String> attributes) {
        this.deviceId = deviceId;
        this.deviceType = deviceType;
        this.attributes = Collections.unmodifiableMap(new LinkedHashMap<String, String>(attributes));
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    public String getRequiredAttribute(String key) {
        String value = attributes.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Attribut manquant : " + key);
        }
        return value;
    }
}

