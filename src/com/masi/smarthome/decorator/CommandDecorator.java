package com.masi.smarthome.decorator;

import com.masi.smarthome.command.Command;

public abstract class CommandDecorator implements Command {

    private final Command delegate;

    protected CommandDecorator(Command delegate) {
        this.delegate = delegate;
    }

    protected Command delegate() {
        return delegate;
    }

    @Override
    public String description() {
        return delegate.description();
    }
}

