package com.masi.smarthome.decorator;

import com.masi.smarthome.command.Command;
import com.masi.smarthome.singleton.AuditService;

public final class LoggingCommandDecorator extends CommandDecorator {

    public LoggingCommandDecorator(Command delegate) {
        super(delegate);
    }

    @Override
    public void execute() {
        AuditService.getInstance().log("Execution commande : " + description());
        delegate().execute();
    }

    @Override
    public void undo() {
        AuditService.getInstance().log("Annulation commande : " + description());
        delegate().undo();
    }
}

