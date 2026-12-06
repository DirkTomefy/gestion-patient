package com.consumer.config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public final class Env {
    private final Map<String, String> values;

    private Env(Map<String, String> values) {
        this.values = values;
    }

    public static Env load(Path file) {
        Map<String, String> values = new HashMap<>();
        if (Files.isRegularFile(file)) {
            try {
                for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                    parseLine(line, values);
                }
            } catch (IOException e) {
                throw new UncheckedIOException("Lecture de " + file + " impossible", e);
            }
        }
        values.putAll(System.getenv());
        return new Env(values);
    }

    private static void parseLine(String line, Map<String, String> values) {
        String l = line.strip();
        if (l.isEmpty() || l.startsWith("#")) return;
        int eq = l.indexOf('=');
        if (eq <= 0) return;
        values.put(l.substring(0, eq).strip(), unquote(l.substring(eq + 1).strip()));
    }

    private static String unquote(String v) {
        if (v.length() >= 2
                && (v.startsWith("\"") && v.endsWith("\"") || v.startsWith("'") && v.endsWith("'"))) {
            return v.substring(1, v.length() - 1);
        }
        return v;
    }

    public String require(String key) {
        String v = values.get(key);
        if (v == null || v.isBlank()) {
            throw new IllegalStateException("Variable '" + key + "' absente du .env");
        }
        return v;
    }

    public String get(String key, String defaultValue) {
        String v = values.get(key);
        return v == null || v.isBlank() ? defaultValue : v;
    }

    public <T> T get(String key, T defaultValue, Function<String, T> parser) {
        String v = values.get(key);
        if (v == null || v.isBlank()) return defaultValue;
        try {
            return parser.apply(v.strip());
        } catch (RuntimeException e) {
            throw new IllegalStateException("Valeur invalide pour '" + key + "' : '" + v + "'", e);
        }
    }
}
