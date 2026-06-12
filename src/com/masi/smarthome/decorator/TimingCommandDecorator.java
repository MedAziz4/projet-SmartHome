package com.masi.smarthome.decorator;

import com.masi.smarthome.command.Command;
import com.masi.smarthome.singleton.AuditService;

public final class TimingCommandDecorator extends CommandDecorator {

    public TimingCommandDecorator(Command delegate) {
        super(delegate);
    }

    @Override
    public void execute() {
        long start = System.nanoTime();
        delegate().execute();
        long elapsed = System.nanoTime() - start;
        AuditService.getInstance().log(description() + " executee en " + elapsed + " ns");
    }

    @Override
    public void undo() {
        long start = System.nanoTime();
        delegate().undo();
        long elapsed = System.nanoTime() - start;
        AuditService.getInstance().log(description() + " annulee en " + elapsed + " ns");
    }
}

