package com.masi.smarthome.factory;

import com.masi.smarthome.device.DimmableDevice;
import com.masi.smarthome.device.Light;
import com.masi.smarthome.device.TemperatureDevice;
import com.masi.smarthome.device.Thermostat;

public final class EcoHomeFactory implements SmartHomeFactory {

    @Override
    public DimmableDevice createLight(String id, String location) {
        return new Light(id, location);
    }

    @Override
    public TemperatureDevice createClimateDevice(String id, String location) {
        return new Thermostat(id, location);
    }

    @Override
    public String getFactoryName() {
        return "EcoHomeFactory";
    }
}

