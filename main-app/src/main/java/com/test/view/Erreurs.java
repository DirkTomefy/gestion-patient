package com.test.view;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Erreurs {
    private final Map<String, String> parChamp = new LinkedHashMap<>();
    private final List<String> globales = new ArrayList<>();

    public Erreurs ajouter(String propriete, String message) {
        parChamp.putIfAbsent(propriete, message);
        return this;
    }

    public Erreurs ajouter(String message) {
        globales.add(message);
        return this;
    }

    public boolean contient(String propriete) { return parChamp.containsKey(propriete); }
    public String get(String propriete) { return parChamp.get(propriete); }
    public List<String> getGlobales() { return globales; }
    public boolean isEmpty() { return parChamp.isEmpty() && globales.isEmpty(); }

    public List<String> toutes() {
        List<String> l = new ArrayList<>(globales);
        l.addAll(parChamp.values());
        return l;
    }
}
