package com.masi.smarthome.core;

import com.masi.smarthome.command.CommandInvoker;
import com.masi.smarthome.device.DimmableDevice;
import com.masi.smarthome.device.DeviceSnapshot;
import com.masi.smarthome.device.SmartDevice;
import com.masi.smarthome.device.TemperatureDevice;
import com.masi.smarthome.factory.SmartHomeFactory;
import com.masi.smarthome.memento.SmartHomeMemento;
import com.masi.smarthome.observer.DeviceObserver;
import com.masi.smarthome.strategy.HomeModeStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SmartHomeController {

    private final SmartHomeFactory factory;
    private final CommandInvoker commandInvoker;
    private final Map<String, SmartDevice> devices = new LinkedHashMap<String, SmartDevice>();

    public SmartHomeController(SmartHomeFactory factory, CommandInvoker commandInvoker) {
        this.factory = factory;
        this.commandInvoker = commandInvoker;
    }

    public DimmableDevice installLight(String id, String location) {
        DimmableDevice light = factory.createLight(id, location);
        register(light);
        return light;
    }

    public TemperatureDevice installClimateDevice(String id, String location) {
        TemperatureDevice climateDevice = factory.createClimateDevice(id, location);
        register(climateDevice);
        return climateDevice;
    }

    public void addGlobalObserver(DeviceObserver observer) {
        for (SmartDevice device : devices.values()) {
            device.addObserver(observer);
        }
    }

    public void applyMode(HomeModeStrategy strategy) {
        strategy.apply(getDevices());
    }

    public SmartHomeMemento saveState(String label) {
        Map<String, DeviceSnapshot> snapshots = new LinkedHashMap<String, DeviceSnapshot>();
        for (SmartDevice device : devices.values()) {
            snapshots.put(device.getId(), device.save());
        }
        return new SmartHomeMemento(label, snapshots);
    }

    public void restoreState(SmartHomeMemento memento) {
        for (Map.Entry<String, DeviceSnapshot> entry : memento.getSnapshots().entrySet()) {
            SmartDevice device = devices.get(entry.getKey());
            if (device != null) {
                device.restore(entry.getValue());
            }
        }
    }

    public List<SmartDevice> getDevices() {
        return Collections.unmodifiableList(new ArrayList<SmartDevice>(devices.values()));
    }

    public SmartDevice findDevice(String id) {
        return devices.get(id);
    }

    public SmartDevice getRequiredDevice(String id) {
        SmartDevice device = devices.get(id);
        if (device == null) {
            throw new IllegalArgumentException("Aucun appareil trouve pour l'identifiant " + id);
        }
        return device;
    }

    public void printCurrentState() {
        System.out.println();
        System.out.println("Etat courant du Smart Home");
        for (SmartDevice device : devices.values()) {
            System.out.println(" - " + device.describeState());
        }
    }

    public String getFactoryName() {
        return factory.getFactoryName();
    }

    public CommandInvoker getCommandInvoker() {
        return commandInvoker;
    }

    private void register(SmartDevice device) {
        devices.put(device.getId(), device);
    }
}
