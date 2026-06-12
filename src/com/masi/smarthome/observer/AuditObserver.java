package com.masi.smarthome.observer;

import com.masi.smarthome.device.SmartDevice;
import com.masi.smarthome.singleton.AuditService;

public final class AuditObserver implements DeviceObserver {

    @Override
    public void onDeviceChanged(SmartDevice device, String event) {
        AuditService.getInstance().log(device.getId() + " -> " + event);
    }
}

