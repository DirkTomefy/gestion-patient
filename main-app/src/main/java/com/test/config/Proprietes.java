package com.test.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Properties;

public final class Proprietes {

    private static final Properties APP = charger("/app.properties");
    private static final Properties LOCAL = charger("/app-local.properties");

    private Proprietes() {}

    private static Properties charger(String ressource) {
        Properties p = new Properties();
        try (InputStream in = Proprietes.class.getResourceAsStream(ressource)) {
            if (in != null) p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Lecture de " + ressource + " impossible", e);
        }
        return p;
    }

    public static String get(String cle) {
        String v = System.getenv(cle.toUpperCase().replace('.', '_'));
        if (v == null || v.isBlank()) v = LOCAL.getProperty(cle);
        if (v == null || v.isBlank()) v = APP.getProperty(cle);
        return v == null || v.isBlank() ? null : v.strip();
    }

    public static boolean cleApiValide(String fournie) {
        String attendue = get("api.cle");
        if (attendue == null || fournie == null) return false;
        return MessageDigest.isEqual(attendue.getBytes(StandardCharsets.UTF_8),
                fournie.strip().getBytes(StandardCharsets.UTF_8));
    }
}
