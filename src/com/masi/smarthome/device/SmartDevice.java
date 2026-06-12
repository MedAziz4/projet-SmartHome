package com.masi.smarthome.device;

import com.masi.smarthome.observer.DeviceObserver;

public interface SmartDevice {

    String getId();

    String getLocation();

    String getCategory();

    DeviceSnapshot save();

    void restore(DeviceSnapshot snapshot);

    void addObserver(DeviceObserver observer);

    void removeObserver(DeviceObserver observer);

    String describeState();
}

