package com.masi.smarthome.device;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Thermostat extends AbstractSmartDevice implements TemperatureDevice {

    private boolean on;
    private int temperature = 22;

    public Thermostat(String id, String location) {
        super(id, location);
    }

    @Override
    public void turnOn() {
        on = true;
        notifyChange("Thermostat active");
    }

    @Override
    public void turnOff() {
        on = false;
        notifyChange("Thermostat desactive");
    }

    @Override
    public boolean isOn() {
        return on;
    }

    @Override
    public void setTemperature(int temperature) {
        ensureTemperatureRange(temperature);
        this.temperature = temperature;
        notifyChange("Temperature fixee a " + temperature + " degres");
    }

    @Override
    public int getTemperature() {
        return temperature;
    }

    @Override
    public String getCategory() {
        return "Thermostat";
    }

    @Override
    public DeviceSnapshot save() {
        Map<String, String> attributes = new LinkedHashMap<String, String>();
        attributes.put("on", Boolean.toString(on));
        attributes.put("temperature", Integer.toString(temperature));
        return new DeviceSnapshot(getId(), getCategory(), attributes);
    }

    @Override
    public void restore(DeviceSnapshot snapshot) {
        validateSnapshot(snapshot);
        on = Boolean.parseBoolean(snapshot.getRequiredAttribute("on"));
        temperature = Integer.parseInt(snapshot.getRequiredAttribute("temperature"));
        notifyChange("Etat du thermostat restaure");
    }

    @Override
    public String describeState() {
        return getCategory() + "{" +
            "id='" + getId() + '\'' +
            ", location='" + getLocation() + '\'' +
            ", on=" + on +
            ", temperature=" + temperature +
            '}';
    }
}

