package com.consumer;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public final class Journal {
    private static final int MAX = 500;

    private final Deque<Evenement> evenements = new ArrayDeque<>();

    public synchronized void ajouter(Evenement evenement) {
        evenements.addFirst(evenement);
        if (evenements.size() > MAX) evenements.removeLast();
    }

    public synchronized List<Evenement> recents() {
        return List.copyOf(evenements);
    }
}
