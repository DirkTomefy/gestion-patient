package com.test.view;

import java.util.Map;
import java.util.regex.Pattern;

public final class Icones {

    private Icones() {}

    public static final String RAVINALA = "<svg class=\"logo\" viewBox=\"0 0 48 48\" aria-hidden=\"true\" focusable=\"false\"><g transform=\"rotate(-72 24 27)\" opacity=\"0.7\"><path d=\"M24 26C20.6 21 20.6 7 24 2c3.4 5 3.4 19 0 24z\" fill=\"currentColor\"/><path d=\"M24 25V4\" stroke=\"var(--logo-nervure, #1E3D35)\" stroke-width=\".8\"/></g><g transform=\"rotate(-48 24 27)\" opacity=\"0.85\"><path d=\"M24 26C20.6 21 20.6 7 24 2c3.4 5 3.4 19 0 24z\" fill=\"currentColor\"/><path d=\"M24 25V4\" stroke=\"var(--logo-nervure, #1E3D35)\" stroke-width=\".8\"/></g><g transform=\"rotate(-24 24 27)\" opacity=\"1\"><path d=\"M24 26C20.6 21 20.6 7 24 2c3.4 5 3.4 19 0 24z\" fill=\"currentColor\"/><path d=\"M24 25V4\" stroke=\"var(--logo-nervure, #1E3D35)\" stroke-width=\".8\"/></g><g transform=\"rotate(0 24 27)\" opacity=\"1\"><path d=\"M24 26C20.6 21 20.6 7 24 2c3.4 5 3.4 19 0 24z\" fill=\"currentColor\"/><path d=\"M24 25V4\" stroke=\"var(--logo-nervure, #1E3D35)\" stroke-width=\".8\"/></g><g transform=\"rotate(24 24 27)\" opacity=\"1\"><path d=\"M24 26C20.6 21 20.6 7 24 2c3.4 5 3.4 19 0 24z\" fill=\"currentColor\"/><path d=\"M24 25V4\" stroke=\"var(--logo-nervure, #1E3D35)\" stroke-width=\".8\"/></g><g transform=\"rotate(48 24 27)\" opacity=\"0.85\"><path d=\"M24 26C20.6 21 20.6 7 24 2c3.4 5 3.4 19 0 24z\" fill=\"currentColor\"/><path d=\"M24 25V4\" stroke=\"var(--logo-nervure, #1E3D35)\" stroke-width=\".8\"/></g><g transform=\"rotate(72 24 27)\" opacity=\"0.7\"><path d=\"M24 26C20.6 21 20.6 7 24 2c3.4 5 3.4 19 0 24z\" fill=\"currentColor\"/><path d=\"M24 25V4\" stroke=\"var(--logo-nervure, #1E3D35)\" stroke-width=\".8\"/></g><rect x=\"22.4\" y=\"26\" width=\"3.2\" height=\"18\" rx=\"1.2\" fill=\"currentColor\" opacity=\".75\"/><path d=\"M14 45h20\" stroke=\"currentColor\" stroke-width=\"1.6\" stroke-linecap=\"round\" opacity=\".5\"/></svg>";

    private static final Pattern NOM = Pattern.compile("[a-z0-9-]+");

    private static final Map<String, String> ALIAS = Map.ofEntries(
            Map.entry("users", "people"),
            Map.entry("user", "person"),
            Map.entry("user-plus", "person-plus"),
            Map.entry("folder", "folder2"),
            Map.entry("filter", "funnel"),
            Map.entry("list", "list-ul"),
            Map.entry("venus", "gender-female"),
            Map.entry("mars", "gender-male"),
            Map.entry("home", "house"),
            Map.entry("logout", "box-arrow-right"),
            Map.entry("login", "box-arrow-in-right"),
            Map.entry("plus", "plus-lg"),
            Map.entry("check", "check-lg"),
            Map.entry("x", "x-lg"),
            Map.entry("calendar", "calendar3"),
            Map.entry("id-card", "person-vcard"),
            Map.entry("map-pin", "geo-alt"),
            Map.entry("refresh", "arrow-clockwise"),
            Map.entry("save", "floppy"));

    public static boolean existe(String nom) {
        return nom != null && NOM.matcher(nom).matches();
    }

    public static String classe(String nom) {
        return "bi bi-" + ALIAS.getOrDefault(nom, nom);
    }

    public static String svg(String nom) {
        return svg(nom, null);
    }

    public static String svg(String nom, String classeEnPlus) {
        if (!existe(nom)) return "";
        return "<i class=\"" + classe(nom) + " icone" + (classeEnPlus == null ? "" : " " + classeEnPlus)
                + "\" aria-hidden=\"true\"></i>";
    }
}
