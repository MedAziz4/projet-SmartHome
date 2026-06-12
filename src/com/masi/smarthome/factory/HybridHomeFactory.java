package com.masi.smarthome.factory;

import com.masi.smarthome.adapter.LegacyAirConditionerAdapter;
import com.masi.smarthome.device.DimmableDevice;
import com.masi.smarthome.device.Light;
import com.masi.smarthome.device.TemperatureDevice;
import com.masi.smarthome.legacy.LegacyAirConditioner;

public final class HybridHomeFactory implements SmartHomeFactory {

    @Override
    public DimmableDevice createLight(String id, String location) {
        return new Light(id, location);
    }

    @Override
    public TemperatureDevice createClimateDevice(String id, String location) {
        return new LegacyAirConditionerAdapter(id, location, new LegacyAirConditioner(location));
    }

    @Override
    public String getFactoryName() {
        return "HybridHomeFactory";
    }
}

