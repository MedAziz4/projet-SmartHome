package com.masi.smarthome.observer;

import com.masi.smarthome.device.SmartDevice;

public interface DeviceObserver {

    void onDeviceChanged(SmartDevice device, String event);
}

