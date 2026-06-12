package com.masi.smarthome.command;

import com.masi.smarthome.device.TemperatureDevice;

public final class SetTemperatureCommand implements Command {

    private final TemperatureDevice device;
    private final int targetTemperature;
    private int previousTemperature;
    private boolean previousPowerState;

    public SetTemperatureCommand(TemperatureDevice device, int targetTemperature) {
        this.device = device;
        this.targetTemperature = targetTemperature;
    }

    @Override
    public void execute() {
        previousTemperature = device.getTemperature();
        previousPowerState = device.isOn();
        if (!device.isOn()) {
            device.turnOn();
        }
        device.setTemperature(targetTemperature);
    }

    @Override
    public void undo() {
        device.setTemperature(previousTemperature);
        if (!previousPowerState) {
            device.turnOff();
        }
    }

    @Override
    public String description() {
        return "Regler la temperature de " + device.getId() + " a " + targetTemperature;
    }
}

