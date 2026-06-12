package com.masi.smarthome.command;

import com.masi.smarthome.device.PowerDevice;

public final class TurnOffCommand implements Command {

    private final PowerDevice device;
    private boolean previousState;

    public TurnOffCommand(PowerDevice device) {
        this.device = device;
    }

    @Override
    public void execute() {
        previousState = device.isOn();
        device.turnOff();
    }

    @Override
    public void undo() {
        if (previousState) {
            device.turnOn();
        }
    }

    @Override
    public String description() {
        return "Eteindre " + device.getId();
    }
}

