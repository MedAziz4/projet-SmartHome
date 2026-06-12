package com.masi.smarthome.legacy;

public final class LegacyAirConditioner {

    private final String zone;
    private boolean coolingEnabled;
    private int targetTemperature = 24;

    public LegacyAirConditioner(String zone) {
        this.zone = zone;
    }

    public void startCooling() {
        coolingEnabled = true;
    }

    public void stopCooling() {
        coolingEnabled = false;
    }

    public void adjustTargetTemperature(int targetTemperature) {
        this.targetTemperature = targetTemperature;
    }

    public boolean isCoolingEnabled() {
        return coolingEnabled;
    }

    public int readTargetTemperature() {
        return targetTemperature;
    }

    public String getZone() {
        return zone;
    }
}

