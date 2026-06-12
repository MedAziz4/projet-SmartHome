package com.masi.smarthome.ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class DashboardView {

    private final ListView<String> devicesList = new ListView<>();

    private final Button btnOn = new Button("Turn ON");
    private final Button btnOff = new Button("Turn OFF");

    private final Button btnUndo = new Button("Undo");
    private final Button btnRedo = new Button("Redo");

    private final Button btnSaveSnapshot =
            new Button("Save Snapshot");

    private final Button btnRestoreSnapshot =
            new Button("Restore Snapshot");

    private final Button btnAddLight =
            new Button("Add Light");

    private final Button btnAddClimate =
            new Button("Add Climate");

    private final Slider brightnessSlider =
            new Slider(0,100,50);

    private final Slider temperatureSlider =
            new Slider(10,30,22);

    private final ComboBox<String> modeCombo =
            new ComboBox<>();

    private final Label stateLabel =
            new Label("No device selected");

    private final TextArea logsArea =
            new TextArea();

    public Scene createScene() {

        BorderPane root = new BorderPane();

        Label title =
                new Label("SMART HOME DASHBOARD");

        title.setStyle(
                "-fx-font-size:22px;" +
                        "-fx-font-weight:bold;"
        );

        VBox top = new VBox(title);
        top.setPadding(new Insets(10));

        VBox left =
                new VBox(
                        10,

                        new Label("Devices"),

                        devicesList,

                        btnAddLight,

                        btnAddClimate
                );

        left.setPadding(new Insets(10));
        left.setPrefWidth(250);

        modeCombo.getItems().addAll(
                "Eco",
                "Night",
                "Comfort",
                "Away"
        );

        VBox center =
                new VBox(
                        15,

                        new Label("Power"),

                        btnOn,
                        btnOff,

                        new Separator(),

                        new Label("Brightness"),

                        brightnessSlider,

                        new Separator(),

                        new Label("Temperature"),

                        temperatureSlider,

                        new Separator(),

                        new Label("Mode"),

                        modeCombo,

                        new Separator(),

                        btnSaveSnapshot,

                        btnRestoreSnapshot,

                        new Separator(),

                        btnUndo,

                        btnRedo
                );

        center.setPadding(new Insets(10));

        logsArea.setEditable(false);

        VBox right =
                new VBox(
                        10,

                        new Label("Current State"),

                        stateLabel,

                        new Separator(),

                        new Label("Logs"),

                        logsArea
                );

        right.setPadding(new Insets(10));
        right.setPrefWidth(400);

        root.setTop(top);
        root.setLeft(left);
        root.setCenter(center);
        root.setRight(right);

        return new Scene(
                root,
                1400,
                750
        );
    }

    public ListView<String> getDevicesList() {
        return devicesList;
    }

    public Button getBtnOn() {
        return btnOn;
    }

    public Button getBtnOff() {
        return btnOff;
    }

    public Button getBtnUndo() {
        return btnUndo;
    }

    public Button getBtnRedo() {
        return btnRedo;
    }

    public Button getBtnSaveSnapshot() {
        return btnSaveSnapshot;
    }

    public Button getBtnRestoreSnapshot() {
        return btnRestoreSnapshot;
    }

    public Button getBtnAddLight() {
        return btnAddLight;
    }

    public Button getBtnAddClimate() {
        return btnAddClimate;
    }

    public Slider getBrightnessSlider() {
        return brightnessSlider;
    }

    public Slider getTemperatureSlider() {
        return temperatureSlider;
    }

    public ComboBox<String> getModeCombo() {
        return modeCombo;
    }

    public Label getStateLabel() {
        return stateLabel;
    }

    public TextArea getLogsArea() {
        return logsArea;
    }


}
