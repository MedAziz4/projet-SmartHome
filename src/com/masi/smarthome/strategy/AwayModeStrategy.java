package com.masi.smarthome.strategy;

import com.masi.smarthome.device.DimmableDevice;
import com.masi.smarthome.device.PowerDevice;
import com.masi.smarthome.device.SmartDevice;
import com.masi.smarthome.device.TemperatureDevice;

import java.util.List;

public final class AwayModeStrategy implements HomeModeStrategy {

    @Override
    public String getName() {
        return "Away";
    }

    @Override
    public void apply(List<SmartDevice> devices) {
        for (SmartDevice device : devices) {
            if (device instanceof DimmableDevice) {
                DimmableDevice dimmableDevice = (DimmableDevice) device;
                dimmableDevice.setBrightness(0);
                dimmableDevice.turnOff();
            } else if (device instanceof TemperatureDevice) {
                TemperatureDevice temperatureDevice = (TemperatureDevice) device;
                temperatureDevice.turnOn();
                temperatureDevice.setTemperature(18);
            } else if (device instanceof PowerDevice) {
                ((PowerDevice) device).turnOff();
            }
        }
    }
}

