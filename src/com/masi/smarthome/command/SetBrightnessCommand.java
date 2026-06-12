package com.masi.smarthome.command;

import com.masi.smarthome.device.DimmableDevice;

public final class SetBrightnessCommand implements Command {

    private final DimmableDevice device;
    private final int targetBrightness;
    private int previousBrightness;
    private boolean previousPowerState;

    public SetBrightnessCommand(DimmableDevice device, int targetBrightness) {
        this.device = device;
        this.targetBrightness = targetBrightness;
    }

    @Override
    public void execute() {
        previousBrightness = device.getBrightness();
        previousPowerState = device.isOn();
        if (!device.isOn()) {
            device.turnOn();
        }
        device.setBrightness(targetBrightness);
    }

    @Override
    public void undo() {
        device.setBrightness(previousBrightness);
        if (!previousPowerState) {
            device.turnOff();
        }
    }

    @Override
    public String description() {
        return "Regler la luminosite de " + device.getId() + " a " + targetBrightness;
    }
}

