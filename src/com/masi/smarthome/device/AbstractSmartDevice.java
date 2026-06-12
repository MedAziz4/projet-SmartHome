package com.masi.smarthome.device;

import com.masi.smarthome.observer.DeviceObserver;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public abstract class AbstractSmartDevice implements SmartDevice {

    private final String id;
    private final String location;
    private final List<DeviceObserver> observers = new CopyOnWriteArrayList<DeviceObserver>();

    protected AbstractSmartDevice(String id, String location) {
        this.id = id;
        this.location = location;
    }

    @Override
    public final String getId() {
        return id;
    }

    @Override
    public final String getLocation() {
        return location;
    }

    @Override
    public void addObserver(DeviceObserver observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(DeviceObserver observer) {
        observers.remove(observer);
    }

    protected final void notifyChange(String event) {
        for (DeviceObserver observer : observers) {
            observer.onDeviceChanged(this, event);
        }
    }

    protected final void validateSnapshot(DeviceSnapshot snapshot) {
        if (!id.equals(snapshot.getDeviceId())) {
            throw new IllegalArgumentException("Snapshot incompatible pour l'appareil " + id);
        }
    }

    protected final void ensureBrightnessRange(int brightness) {
        if (brightness < 0 || brightness > 100) {
            throw new IllegalArgumentException("La luminosite doit etre comprise entre 0 et 100");
        }
    }

    protected final void ensureTemperatureRange(int temperature) {
        if (temperature < 10 || temperature > 30) {
            throw new IllegalArgumentException("La temperature doit etre comprise entre 10 et 30");
        }
    }
}

