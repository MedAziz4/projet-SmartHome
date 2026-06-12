package com.masi.smarthome.device;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Light extends AbstractSmartDevice implements DimmableDevice {

    private boolean on;
    private int brightness = 50;

    public Light(String id, String location) {
        super(id, location);
    }

    @Override
    public void turnOn() {
        on = true;
        notifyChange("Lampe allumee");
    }

    @Override
    public void turnOff() {
        on = false;
        notifyChange("Lampe eteinte");
    }

    @Override
    public boolean isOn() {
        return on;
    }

    @Override
    public void setBrightness(int brightness) {
        ensureBrightnessRange(brightness);
        this.brightness = brightness;
        notifyChange("Luminosite reglee a " + brightness + "%");
    }

    @Override
    public int getBrightness() {
        return brightness;
    }

    @Override
    public String getCategory() {
        return "Light";
    }

    @Override
    public DeviceSnapshot save() {
        Map<String, String> attributes = new LinkedHashMap<String, String>();
        attributes.put("on", Boolean.toString(on));
        attributes.put("brightness", Integer.toString(brightness));
        return new DeviceSnapshot(getId(), getCategory(), attributes);
    }

    @Override
    public void restore(DeviceSnapshot snapshot) {
        validateSnapshot(snapshot);
        on = Boolean.parseBoolean(snapshot.getRequiredAttribute("on"));
        brightness = Integer.parseInt(snapshot.getRequiredAttribute("brightness"));
        notifyChange("Etat de la lampe restaure");
    }

    @Override
    public String describeState() {
        return getCategory() + "{" +
            "id='" + getId() + '\'' +
            ", location='" + getLocation() + '\'' +
            ", on=" + on +
            ", brightness=" + brightness +
            '}';
    }
}

