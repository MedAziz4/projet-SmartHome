package com.masi.smarthome.device;

public interface DimmableDevice extends PowerDevice {

    void setBrightness(int brightness);

    int getBrightness();
}

