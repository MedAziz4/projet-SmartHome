package com.masi.smarthome.singleton;

import java.util.ArrayList;
import java.util.List;

public final class AuditService {

    private final List<String> logs = new ArrayList<String>();

    private AuditService() {
    }

    private static final class Holder {
        private static final AuditService INSTANCE = new AuditService();
    }

    public static AuditService getInstance() {
        return Holder.INSTANCE;
    }

    public synchronized void log(String message) {
        logs.add(message);
        System.out.println("[Audit] " + message);
    }

    public synchronized List<String> getLogsSnapshot() {
        return new ArrayList<String>(logs);
    }
}

