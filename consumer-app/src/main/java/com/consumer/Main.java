package com.consumer;

import java.nio.file.Path;

import com.consumer.config.Env;

public final class Main {
    public static void main(String[] args) {
        try {
            Env env = Env.load(Path.of(args.length > 0 ? args[0] : ".env"));
            Journal journal = new Journal();
            Consommateur consommateur = new Consommateur(env, journal);
            new PageWeb(env.get("CONSUMER_PORT", 8090, Integer::parseInt), journal).demarrer();
            consommateur.demarrer();
        } catch (Exception e) {
            System.err.println("Erreur : " + (e.getMessage() != null ? e.getMessage() : e.toString()));
            System.exit(1);
        }
    }
}
