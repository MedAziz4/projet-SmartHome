package com.masi.smarthome.ui;

import com.masi.smarthome.command.Command;
import com.masi.smarthome.command.SetBrightnessCommand;
import com.masi.smarthome.command.SetTemperatureCommand;
import com.masi.smarthome.command.TurnOffCommand;
import com.masi.smarthome.command.TurnOnCommand;
import com.masi.smarthome.core.SmartHomeController;
import com.masi.smarthome.decorator.LoggingCommandDecorator;
import com.masi.smarthome.decorator.TimingCommandDecorator;
import com.masi.smarthome.device.DimmableDevice;
import com.masi.smarthome.device.PowerDevice;
import com.masi.smarthome.device.SmartDevice;
import com.masi.smarthome.device.TemperatureDevice;
import com.masi.smarthome.memento.SnapshotHistory;
import com.masi.smarthome.memento.SmartHomeMemento;
import com.masi.smarthome.singleton.AuditService;
import com.masi.smarthome.strategy.AwayModeStrategy;
import com.masi.smarthome.strategy.ComfortModeStrategy;
import com.masi.smarthome.strategy.EcoModeStrategy;
import com.masi.smarthome.strategy.NightModeStrategy;

import java.time.format.DateTimeFormatter;
import java.util.List;

public final class SmartHomeRuntime {

    private static final DateTimeFormatter SNAPSHOT_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SmartHomeController controller;
    private final SnapshotHistory history;
    private String currentMode = "Manual";
    private int nextLightNumber;
    private int nextClimateNumber;

    public SmartHomeRuntime(SmartHomeController controller, SnapshotHistory history) {
        this.controller = controller;
        this.history = history;
        this.nextLightNumber = countDevicesByCategory(controller.getDevices(), "Light") + 1;
        this.nextClimateNumber = countClimateDevices(controller.getDevices()) + 1;
    }

    public synchronized void turnOn(String deviceId) {
        currentMode = "Manual";
        PowerDevice device = asPowerDevice(deviceId);
        executeCommand(new TurnOnCommand(device));
    }

    public synchronized void turnOff(String deviceId) {
        currentMode = "Manual";
        PowerDevice device = asPowerDevice(deviceId);
        executeCommand(new TurnOffCommand(device));
    }

    public synchronized void setBrightness(String deviceId, int brightness) {
        currentMode = "Manual";
        DimmableDevice device = asDimmableDevice(deviceId);
        executeCommand(new SetBrightnessCommand(device, brightness));
    }

    public synchronized void setTemperature(String deviceId, int temperature) {
        currentMode = "Manual";
        TemperatureDevice device = asTemperatureDevice(deviceId);
        executeCommand(new SetTemperatureCommand(device, temperature));
    }

    public synchronized void applyNightMode() {
        controller.applyMode(new NightModeStrategy());
        currentMode = "Night";
        AuditService.getInstance().log("Mode applique : Night");
    }

    public synchronized void applyAwayMode() {
        controller.applyMode(new AwayModeStrategy());
        currentMode = "Away";
        AuditService.getInstance().log("Mode applique : Away");
    }

    public synchronized void applyEcoMode() {
        controller.applyMode(new EcoModeStrategy());
        currentMode = "Eco";
        AuditService.getInstance().log("Mode applique : Eco");
    }

    public synchronized void applyComfortMode() {
        controller.applyMode(new ComfortModeStrategy());
        currentMode = "Comfort";
        AuditService.getInstance().log("Mode applique : Comfort");
    }

    public synchronized void addLight(String location) {
        String normalizedLocation = normalizeLocation(location, "Nouvelle zone");
        String deviceId = String.format("LIGHT-%02d", nextLightNumber++);
        controller.installLight(deviceId, normalizedLocation);
        AuditService.getInstance().log("Nouvelle lampe ajoutee : " + deviceId + " dans " + normalizedLocation);
    }

    public synchronized void addClimateDevice(String location) {
        String normalizedLocation = normalizeLocation(location, "Nouvelle zone");
        String deviceId = String.format("CLIMATE-%02d", nextClimateNumber++);
        controller.installClimateDevice(deviceId, normalizedLocation);
        AuditService.getInstance().log("Nouveau climatiseur ajoute : " + deviceId + " dans " + normalizedLocation);
    }

    public synchronized void runWelcomeScenario() {
        turnOn("LIGHT-01");
        setBrightness("LIGHT-01", 80);
        turnOn("LIGHT-02");
        setBrightness("LIGHT-02", 45);
        setTemperature("CLIMATE-01", 22);
        saveSnapshot("Scenario accueil");
        currentMode = "Welcome Demo";
        AuditService.getInstance().log("Scenario execute : Welcome Demo");
    }

    public synchronized void runSecurityScenario() {
        applyAwayMode();
        saveSnapshot("Scenario securite");
        currentMode = "Security Demo";
        AuditService.getInstance().log("Scenario execute : Security Demo");
    }

    public synchronized void saveSnapshot(String label) {
        String effectiveLabel = label == null || label.trim().isEmpty()
                ? "Snapshot " + (history.size() + 1)
                : label.trim();
        SmartHomeMemento memento = controller.saveState(effectiveLabel);
        history.save(memento);
        AuditService.getInstance().log("Snapshot sauvegarde : " + effectiveLabel);
    }

    public synchronized void restoreLatestSnapshot() {
        SmartHomeMemento memento = history.latest();
        controller.restoreState(memento);
        currentMode = "Restored";
        AuditService.getInstance().log("Snapshot restaure : " + memento.getLabel());
    }

    public synchronized void restoreSnapshot(String snapshotId) {
        SmartHomeMemento memento = history.findRequiredById(snapshotId);
        controller.restoreState(memento);
        currentMode = "Restored";
        AuditService.getInstance().log("Snapshot restaure : " + memento.getLabel());
    }

    public synchronized boolean undoLastCommand() {
        boolean undone = controller.getCommandInvoker().undoLast();
        if (undone) {
            currentMode = "Manual";
            AuditService.getInstance().log("Derniere commande annulee");
        }
        return undone;
    }

    public synchronized boolean redoLastCommand() {
        boolean redone = controller.getCommandInvoker().redoLast();
        if (redone) {
            currentMode = "Manual";
            AuditService.getInstance().log("Derniere commande rejouee");
        }
        return redone;
    }

    public synchronized String buildStateJson() {
        StringBuilder builder = new StringBuilder();
        List<SmartDevice> devices = controller.getDevices();
        List<SmartHomeMemento> snapshots = history.getSnapshots();
        List<String> logs = AuditService.getInstance().getLogsSnapshot();

        builder.append("{");
        appendJsonField(builder, "factory", controller.getFactoryName());
        builder.append(",");
        appendJsonField(builder, "projectName", "Projet MASI Smart Home");
        builder.append(",");
        appendJsonField(builder, "projectSubtitle", "Plateforme web locale de demonstration des design patterns");
        builder.append(",");
        appendJsonField(builder, "currentMode", currentMode);
        builder.append(",");
        builder.append("\"deviceCount\":").append(devices.size()).append(",");
        builder.append("\"snapshotCount\":").append(snapshots.size()).append(",");
        builder.append("\"activeDeviceCount\":").append(countActiveDevices(devices)).append(",");
        builder.append("\"lightCount\":").append(countDevicesByCategory(devices, "Light")).append(",");
        builder.append("\"climateCount\":").append(countClimateDevices(devices)).append(",");
        builder.append("\"auditCount\":").append(logs.size()).append(",");
        builder.append("\"canUndo\":").append(controller.getCommandInvoker().canUndo()).append(",");
        builder.append("\"canRedo\":").append(controller.getCommandInvoker().canRedo()).append(",");
        builder.append("\"undoCount\":").append(controller.getCommandInvoker().undoCount()).append(",");
        builder.append("\"redoCount\":").append(controller.getCommandInvoker().redoCount()).append(",");
        builder.append("\"devices\":[");
        for (int i = 0; i < devices.size(); i++) {
            if (i > 0) {
                builder.append(",");
            }
            appendDeviceJson(builder, devices.get(i));
        }
        builder.append("],");
        builder.append("\"snapshots\":[");
        for (int i = 0; i < snapshots.size(); i++) {
            if (i > 0) {
                builder.append(",");
            }
            SmartHomeMemento snapshot = snapshots.get(i);
            builder.append("{");
            appendJsonField(builder, "id", snapshot.getSnapshotId());
            builder.append(",");
            appendJsonField(builder, "label", snapshot.getLabel());
            builder.append(",");
            appendJsonField(builder, "createdAt", SNAPSHOT_FORMAT.format(snapshot.getCreatedAt()));
            builder.append("}");
        }
        builder.append("],");
        builder.append("\"logs\":[");
        int start = Math.max(0, logs.size() - 18);
        for (int i = start; i < logs.size(); i++) {
            if (i > start) {
                builder.append(",");
            }
            appendJsonString(builder, logs.get(i));
        }
        builder.append("]");
        builder.append("}");
        return builder.toString();
    }

    public SmartHomeController getController() {
        return controller;
    }

    public synchronized boolean hasSnapshots() {
        return history.size() > 0;
    }

    private void executeCommand(Command command) {
        Command decoratedCommand = new LoggingCommandDecorator(
                new TimingCommandDecorator(command)
        );
        controller.getCommandInvoker().execute(decoratedCommand);
    }

    private PowerDevice asPowerDevice(String deviceId) {
        SmartDevice device = controller.getRequiredDevice(deviceId);
        if (!(device instanceof PowerDevice)) {
            throw new IllegalArgumentException("L'appareil " + deviceId + " ne supporte pas on/off");
        }
        return (PowerDevice) device;
    }

    private DimmableDevice asDimmableDevice(String deviceId) {
        SmartDevice device = controller.getRequiredDevice(deviceId);
        if (!(device instanceof DimmableDevice)) {
            throw new IllegalArgumentException("L'appareil " + deviceId + " ne supporte pas la luminosite");
        }
        return (DimmableDevice) device;
    }

    private TemperatureDevice asTemperatureDevice(String deviceId) {
        SmartDevice device = controller.getRequiredDevice(deviceId);
        if (!(device instanceof TemperatureDevice)) {
            throw new IllegalArgumentException("L'appareil " + deviceId + " ne supporte pas la temperature");
        }
        return (TemperatureDevice) device;
    }

    private String normalizeLocation(String location, String defaultValue) {
        if (location == null || location.trim().isEmpty()) {
            return defaultValue;
        }
        return location.trim();
    }

    private void appendDeviceJson(StringBuilder builder, SmartDevice device) {
        builder.append("{");
        appendJsonField(builder, "id", device.getId());
        builder.append(",");
        appendJsonField(builder, "location", device.getLocation());
        builder.append(",");
        appendJsonField(builder, "category", device.getCategory());

        if (device instanceof PowerDevice) {
            builder.append(",\"on\":").append(((PowerDevice) device).isOn());
        }

        if (device instanceof DimmableDevice) {
            builder.append(",\"brightness\":").append(((DimmableDevice) device).getBrightness());
        }

        if (device instanceof TemperatureDevice) {
            builder.append(",\"temperature\":").append(((TemperatureDevice) device).getTemperature());
        }

        builder.append(",");
        appendJsonField(builder, "description", device.describeState());
        builder.append("}");
    }

    private int countActiveDevices(List<SmartDevice> devices) {
        int count = 0;
        for (SmartDevice device : devices) {
            if (device instanceof PowerDevice && ((PowerDevice) device).isOn()) {
                count++;
            }
        }
        return count;
    }

    private int countDevicesByCategory(List<SmartDevice> devices, String category) {
        int count = 0;
        for (SmartDevice device : devices) {
            if (category.equals(device.getCategory())) {
                count++;
            }
        }
        return count;
    }

    private int countClimateDevices(List<SmartDevice> devices) {
        int count = 0;
        for (SmartDevice device : devices) {
            if (device instanceof TemperatureDevice) {
                count++;
            }
        }
        return count;
    }

    private void appendJsonField(StringBuilder builder, String key, String value) {
        builder.append("\"").append(escapeJson(key)).append("\":");
        appendJsonString(builder, value);
    }

    private void appendJsonString(StringBuilder builder, String value) {
        builder.append("\"").append(escapeJson(value)).append("\"");
    }

    private String escapeJson(String value) {
        String escaped = value.replace("\\", "\\\\");
        escaped = escaped.replace("\"", "\\\"");
        escaped = escaped.replace("\r", "\\r");
        escaped = escaped.replace("\n", "\\n");
        return escaped;
    }
}