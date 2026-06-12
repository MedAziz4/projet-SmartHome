package com.masi.smarthome.ui;

import com.masi.smarthome.command.CommandInvoker;
import com.masi.smarthome.core.SmartHomeController;
import com.masi.smarthome.factory.HybridHomeFactory;
import com.masi.smarthome.memento.SnapshotHistory;
import com.masi.smarthome.observer.AuditObserver;
import com.masi.smarthome.singleton.AuditService;

import javafx.application.Application;
import javafx.stage.Stage;

public class SmartHomeFXApplication extends Application {

    private DashboardView view;
    private SmartHomeRuntime runtime;

    @Override
    public void start(Stage stage) {

        SmartHomeController controller =
                new SmartHomeController(
                        new HybridHomeFactory(),
                        new CommandInvoker()
                );

        controller.installLight("LIGHT-01", "Salon");
        controller.installLight("LIGHT-02", "Cuisine");
        controller.installLight("LIGHT-03", "Bureau");

        controller.installClimateDevice("CLIMATE-01", "Salon");
        controller.installClimateDevice("CLIMATE-02", "Chambre");

        controller.addGlobalObserver(
                new AuditObserver()
        );

        runtime =
                new SmartHomeRuntime(
                        controller,
                        new SnapshotHistory()
                );

        runtime.saveSnapshot("Etat Initial");

        view = new DashboardView();

        refreshDevices();

        view.getDevicesList()
                .getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldVal, newVal) -> {

                    refreshState();
                });

        view.getBtnAddLight().setOnAction(e -> {

            runtime.addLight("Nouvelle Piece");

            refreshDevices();
            refreshLogs();
        });

        view.getBtnAddClimate().setOnAction(e -> {

            runtime.addClimateDevice("Nouvelle Piece");

            refreshDevices();
            refreshLogs();
        });

        view.getBtnOn().setOnAction(e -> {

            String id =
                    view.getDevicesList()
                            .getSelectionModel()
                            .getSelectedItem();

            if(id != null){

                runtime.turnOn(id);

                refreshState();
                refreshLogs();
            }
        });

        view.getBtnOff().setOnAction(e -> {

            String id =
                    view.getDevicesList()
                            .getSelectionModel()
                            .getSelectedItem();

            if(id != null){

                runtime.turnOff(id);

                refreshState();
                refreshLogs();
            }
        });

        view.getBtnUndo().setOnAction(e -> {

            runtime.undoLastCommand();

            refreshState();
            refreshLogs();
        });

        view.getBtnRedo().setOnAction(e -> {

            runtime.redoLastCommand();

            refreshState();
            refreshLogs();
        });

        view.getBtnSaveSnapshot().setOnAction(e -> {

            runtime.saveSnapshot("Snapshot");

            refreshLogs();
        });

        view.getBtnRestoreSnapshot().setOnAction(e -> {

            if(runtime.hasSnapshots()){

                runtime.restoreLatestSnapshot();

                refreshDevices();
                refreshState();
                refreshLogs();
            }
        });

        view.getModeCombo().setOnAction(e -> {

            String mode =
                    view.getModeCombo()
                            .getValue();

            if(mode == null){
                return;
            }

            switch(mode){

                case "Eco":
                    runtime.applyEcoMode();
                    break;

                case "Night":
                    runtime.applyNightMode();
                    break;

                case "Comfort":
                    runtime.applyComfortMode();
                    break;

                case "Away":
                    runtime.applyAwayMode();
                    break;
            }

            refreshState();
            refreshLogs();
        });

        view.getBrightnessSlider()
                .valueProperty()
                .addListener((obs, oldVal, newVal) -> {

                    String id =
                            view.getDevicesList()
                                    .getSelectionModel()
                                    .getSelectedItem();

                    if(id != null &&
                            id.startsWith("LIGHT")) {

                        runtime.setBrightness(
                                id,
                                newVal.intValue()
                        );

                        refreshState();
                        refreshLogs();
                    }
                });

        view.getTemperatureSlider()
                .valueProperty()
                .addListener((obs, oldVal, newVal) -> {

                    String id =
                            view.getDevicesList()
                                    .getSelectionModel()
                                    .getSelectedItem();

                    if(id != null &&
                            id.startsWith("CLIMATE")) {

                        runtime.setTemperature(
                                id,
                                newVal.intValue()
                        );

                        refreshState();
                        refreshLogs();
                    }
                });

        stage.setTitle(
                "Smart Home Dashboard"
        );

        stage.setScene(
                view.createScene()
        );

        stage.show();

        refreshLogs();
    }
    private void refreshDevices() {

        view.getDevicesList()
                .getItems()
                .clear();

        runtime.getController()
                .getDevices()
                .forEach(device ->
                        view.getDevicesList()
                                .getItems()
                                .add(device.getId())
                );
    }

    private void refreshState() {

        String id =
                view.getDevicesList()
                        .getSelectionModel()
                        .getSelectedItem();

        if(id == null){
            return;
        }

        var device =
                runtime.getController()
                        .getRequiredDevice(id);

        view.getStateLabel()
                .setText(
                        device.describeState()
                );

        if(id.startsWith("LIGHT")){

            int brightness =
                    ((com.masi.smarthome.device.DimmableDevice)
                            device)
                            .getBrightness();

            view.getBrightnessSlider()
                    .setValue(brightness);
        }

        if(id.startsWith("CLIMATE")){

            int temperature =
                    ((com.masi.smarthome.device.TemperatureDevice)
                            device)
                            .getTemperature();

            view.getTemperatureSlider()
                    .setValue(temperature);
        }
    }

    private void refreshLogs(){

        StringBuilder sb =
                new StringBuilder();

        for(String log :
                AuditService
                        .getInstance()
                        .getLogsSnapshot()){

            sb.append(log)
                    .append("\n");
        }

        view.getLogsArea()
                .setText(sb.toString());
    }

    public static void main(String[] args) {
        launch(args);
    }

}
