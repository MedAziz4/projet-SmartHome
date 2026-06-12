package com.masi.smarthome.factory;

import com.masi.smarthome.device.DimmableDevice;
import com.masi.smarthome.device.TemperatureDevice;

public interface SmartHomeFactory {

    DimmableDevice createLight(String id, String location);

    TemperatureDevice createClimateDevice(String id, String location);

    String getFactoryName();
}

