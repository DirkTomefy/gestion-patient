package com.qrcode;

import java.nio.file.Path;

public class Arguments {

    public static final String USAGE = "Usage : java -jar qrcode-generator.jar [--override | --listen] [chemin/.env]";

    private final Path envFile;
    private final boolean override;
    private final boolean listen;

    public Arguments(Path envFile, boolean override, boolean listen) {
        this.envFile = envFile;
        this.override = override;
        this.listen = listen;
    }

    public Path envFile() { return envFile; }

    public boolean override() { return override; }

    public boolean listen() { return listen; }

    public static Arguments parse(String[] args) {
        Path envFile = Path.of(".env");
        boolean override = false;
        boolean listen = false;
        boolean envDonne = false;
        for (String a : args) {
            if (a.equals("--override")) {
                override = true;
            } else if (a.equals("--listen")) {
                listen = true;
            } else if (a.equals("--help") || a.equals("-h")) {
                throw new IllegalArgumentException(USAGE);
            } else if (a.startsWith("-")) {
                throw new IllegalArgumentException("Option inconnue : " + a + "\n" + USAGE);
            } else if (envDonne) {
                throw new IllegalArgumentException("Un seul fichier .env attendu.\n" + USAGE);
            } else {
                envFile = Path.of(a);
                envDonne = true;
            }
        }
        if (override && listen) {
            throw new IllegalArgumentException("--override et --listen s'excluent.\n" + USAGE);
        }
        return new Arguments(envFile, override, listen);
    }
}
