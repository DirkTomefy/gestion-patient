package com.qrcode;

import java.nio.file.Path;

public record Arguments(Path envFile, boolean override) {

    public static final String USAGE = "Usage : java -jar qrcode-generator.jar [--override] [chemin/.env]";

    public static Arguments parse(String[] args) {
        Path envFile = Path.of(".env");
        boolean override = false;
        boolean envDonne = false;
        for (String a : args) {
            if (a.equals("--override")) {
                override = true;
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
        return new Arguments(envFile, override);
    }
}
