package com.masi.smarthome.observer;

import com.masi.smarthome.device.SmartDevice;

public final class ConsoleDashboard implements DeviceObserver {

    @Override
    public void onDeviceChanged(SmartDevice device, String event) {
        System.out.println("[Dashboard] " + device.getId() + " -> " + event);
    }
}

