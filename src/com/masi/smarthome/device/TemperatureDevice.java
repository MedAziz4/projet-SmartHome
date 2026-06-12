package com.masi.smarthome.device;

public interface TemperatureDevice extends PowerDevice {

    void setTemperature(int temperature);

    int getTemperature();
}

