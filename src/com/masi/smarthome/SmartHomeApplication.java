    package com.masi.smarthome;

import com.masi.smarthome.command.Command;
import com.masi.smarthome.command.CommandInvoker;
import com.masi.smarthome.command.SetBrightnessCommand;
import com.masi.smarthome.command.SetTemperatureCommand;
import com.masi.smarthome.command.TurnOnCommand;
import com.masi.smarthome.core.SmartHomeController;
import com.masi.smarthome.decorator.LoggingCommandDecorator;
import com.masi.smarthome.decorator.TimingCommandDecorator;
import com.masi.smarthome.device.DimmableDevice;
import com.masi.smarthome.device.TemperatureDevice;
import com.masi.smarthome.factory.HybridHomeFactory;
import com.masi.smarthome.factory.SmartHomeFactory;
import com.masi.smarthome.memento.SnapshotHistory;
import com.masi.smarthome.memento.SmartHomeMemento;
import com.masi.smarthome.observer.ConsoleDashboard;
import com.masi.smarthome.strategy.AwayModeStrategy;
import com.masi.smarthome.strategy.NightModeStrategy;

public final class SmartHomeApplication {

    private SmartHomeApplication() {
    }

    public static void main(String[] args) {
        SmartHomeFactory factory = new HybridHomeFactory();
        CommandInvoker invoker = new CommandInvoker();
        SmartHomeController controller = new SmartHomeController(factory, invoker);

        DimmableDevice livingRoomLight = controller.installLight("LIGHT-01", "Salon");
        DimmableDevice kitchenLight = controller.installLight("LIGHT-02", "Cuisine");
        TemperatureDevice climateDevice = controller.installClimateDevice("CLIMATE-01", "Salon");

        controller.addGlobalObserver(new ConsoleDashboard());

        SnapshotHistory history = new SnapshotHistory();
        SmartHomeMemento initialState = controller.saveState("Etat initial");
        history.save(initialState);

        Command turnOnLivingRoomLight = new LoggingCommandDecorator(
            new TimingCommandDecorator(new TurnOnCommand(livingRoomLight))
        );
        Command dimLivingRoomLight = new LoggingCommandDecorator(
            new SetBrightnessCommand(livingRoomLight, 60)
        );
        Command coolSalon = new LoggingCommandDecorator(
            new SetTemperatureCommand(climateDevice, 21)
        );

        invoker.execute(turnOnLivingRoomLight);
        invoker.execute(dimLivingRoomLight);
        invoker.execute(coolSalon);

        controller.applyMode(new NightModeStrategy());
        SmartHomeMemento nightModeState = controller.saveState("Apres mode nuit");
        history.save(nightModeState);

        invoker.undoLast();
        invoker.redoLast();

        controller.applyMode(new AwayModeStrategy());
        controller.printCurrentState();

        System.out.println();
        System.out.println("Restauration du dernier snapshot sauvegarde...");
        controller.restoreState(history.latest());
        controller.printCurrentState();

        System.out.println();
        System.out.println("Factory utilisee : " + controller.getFactoryName());
        System.out.println("Deuxieme lumiere : " + kitchenLight.describeState());
    }
}
