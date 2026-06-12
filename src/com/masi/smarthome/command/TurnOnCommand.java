package com.masi.smarthome.command;

import com.masi.smarthome.device.PowerDevice;

public final class TurnOnCommand implements Command {

    private final PowerDevice device;
    private boolean previousState;

    public TurnOnCommand(PowerDevice device) {
        this.device = device;
    }

    @Override
    public void execute() {
        previousState = device.isOn();
        device.turnOn();
    }

    @Override
    public void undo() {
        if (!previousState) {
            device.turnOff();
        }
    }

    @Override
    public String description() {
        return "Allumer " + device.getId();
    }
}

