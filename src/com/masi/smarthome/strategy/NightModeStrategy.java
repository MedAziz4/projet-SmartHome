package com.masi.smarthome.strategy;

import com.masi.smarthome.device.DimmableDevice;
import com.masi.smarthome.device.SmartDevice;
import com.masi.smarthome.device.TemperatureDevice;

import java.util.List;

public final class NightModeStrategy implements HomeModeStrategy {

    @Override
    public String getName() {
        return "Night";
    }

    @Override
    public void apply(List<SmartDevice> devices) {
        for (SmartDevice device : devices) {
            if (device instanceof DimmableDevice) {
                DimmableDevice dimmableDevice = (DimmableDevice) device;
                dimmableDevice.turnOn();
                dimmableDevice.setBrightness(30);
            }

            if (device instanceof TemperatureDevice) {
                TemperatureDevice temperatureDevice = (TemperatureDevice) device;
                temperatureDevice.turnOn();
                temperatureDevice.setTemperature(20);
            }
        }
    }
}
