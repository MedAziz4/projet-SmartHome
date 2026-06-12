package com.masi.smarthome.command;

public interface Command {

    void execute();

    void undo();

    String description();
}

