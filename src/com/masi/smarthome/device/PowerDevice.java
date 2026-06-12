package com.masi.smarthome.device;

public interface PowerDevice extends SmartDevice {

    void turnOn();

    void turnOff();

    boolean isOn();
}

