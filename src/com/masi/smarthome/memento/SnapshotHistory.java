package com.masi.smarthome.memento;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class SnapshotHistory {

    private final Deque<SmartHomeMemento> history = new ArrayDeque<SmartHomeMemento>();

    public synchronized void save(SmartHomeMemento memento) {
        history.push(memento);
    }

    public synchronized SmartHomeMemento latest() {
        if (history.isEmpty()) {
            throw new IllegalStateException("Aucun snapshot disponible");
        }
        return history.peek();
    }

    public synchronized int size() {
        return history.size();
    }

    public synchronized List<SmartHomeMemento> getSnapshots() {
        return new ArrayList<SmartHomeMemento>(history);
    }

    public synchronized SmartHomeMemento findRequiredById(String snapshotId) {
        for (SmartHomeMemento snapshot : history) {
            if (snapshot.getSnapshotId().equals(snapshotId)) {
                return snapshot;
            }
        }
        throw new IllegalArgumentException("Aucun snapshot trouve pour l'identifiant " + snapshotId);
    }
}

