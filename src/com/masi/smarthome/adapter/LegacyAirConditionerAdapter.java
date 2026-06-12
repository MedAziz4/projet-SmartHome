package com.masi.smarthome.adapter;

import com.masi.smarthome.device.AbstractSmartDevice;
import com.masi.smarthome.device.DeviceSnapshot;
import com.masi.smarthome.device.TemperatureDevice;
import com.masi.smarthome.legacy.LegacyAirConditioner;

import java.util.LinkedHashMap;
import java.util.Map;

public final class LegacyAirConditionerAdapter extends AbstractSmartDevice implements TemperatureDevice {

    private final LegacyAirConditioner legacyAirConditioner;

    public LegacyAirConditionerAdapter(String id, String location, LegacyAirConditioner legacyAirConditioner) {
        super(id, location);
        this.legacyAirConditioner = legacyAirConditioner;
    }

    @Override
    public void turnOn() {
        legacyAirConditioner.startCooling();
        notifyChange("Climatiseur legacy active");
    }

    @Override
    public void turnOff() {
        legacyAirConditioner.stopCooling();
        notifyChange("Climatiseur legacy desactive");
    }

    @Override
    public boolean isOn() {
        return legacyAirConditioner.isCoolingEnabled();
    }

    @Override
    public void setTemperature(int temperature) {
        ensureTemperatureRange(temperature);
        legacyAirConditioner.adjustTargetTemperature(temperature);
        notifyChange("Temperature legacy fixee a " + temperature + " degres");
    }

    @Override
    public int getTemperature() {
        return legacyAirConditioner.readTargetTemperature();
    }

    @Override
    public String getCategory() {
        return "LegacyClimateDevice";
    }

    @Override
    public DeviceSnapshot save() {
        Map<String, String> attributes = new LinkedHashMap<String, String>();
        attributes.put("on", Boolean.toString(isOn()));
        attributes.put("temperature", Integer.toString(getTemperature()));
        return new DeviceSnapshot(getId(), getCategory(), attributes);
    }

    @Override
    public void restore(DeviceSnapshot snapshot) {
        validateSnapshot(snapshot);
        boolean on = Boolean.parseBoolean(snapshot.getRequiredAttribute("on"));
        int temperature = Integer.parseInt(snapshot.getRequiredAttribute("temperature"));
        setTemperature(temperature);
        if (on) {
            turnOn();
        } else {
            turnOff();
        }
        notifyChange("Etat legacy restaure");
    }

    @Override
    public String describeState() {
        return getCategory() + "{" +
            "id='" + getId() + '\'' +
            ", location='" + getLocation() + '\'' +
            ", on=" + isOn() +
            ", temperature=" + getTemperature() +
            '}';
    }
}

