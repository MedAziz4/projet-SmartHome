package com.masi.smarthome.strategy;

import com.masi.smarthome.device.SmartDevice;

import java.util.List;

public interface HomeModeStrategy {

    String getName();

    void apply(List<SmartDevice> devices);
}

