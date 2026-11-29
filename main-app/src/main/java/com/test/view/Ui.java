package com.test.view;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.regex.Pattern;

public final class Ui {

    private static final Pattern HEX = Pattern.compile("#[0-9A-Fa-f]{3,8}");
    private static final Pattern NOM = Pattern.compile("[a-z0-9-]+");
    private static final Properties CONFIG = charger("/ui.properties");

    private Ui() {}

    private static Properties charger(String ressource) {
        Properties p = new Properties();
        try (InputStream in = Ui.class.getResourceAsStream(ressource)) {
            if (in != null) p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Lecture de " + ressource + " impossible", e);
        }
        return p;
    }

    public static String get(String cle, String defaut) {
        String v = CONFIG.getProperty(cle);
        return v == null || v.isBlank() ? defaut : v.strip();
    }

    public static String cle(String libelle) {
        String s = Normalizer.normalize(libelle, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase();
        return s.replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    public static String couleurBouton(String cle) {
        return get("bouton." + cle, get("bouton.defaut", "primaire"));
    }

    public static String iconeBouton(String cle) {
        return get("bouton." + cle + ".icone", null);
    }

    public static String attributsBouton(String couleur, String classesEnPlus) {
        return attributsBouton(couleur, classesEnPlus, null);
    }

    public static String attributsBouton(String couleur, String classesEnPlus, String styleEnPlus) {
        StringBuilder classes = new StringBuilder("btn btn-dfw");
        StringBuilder style = new StringBuilder();
        for (String mot : couleur.trim().split("\\s+")) {
            if (mot.isEmpty()) continue;
            if (HEX.matcher(mot).matches()) {
                style.append("--btn-couleur:").append(mot).append(';');
            } else if (NOM.matcher(mot).matches()) {
                classes.append(" btn-dfw--").append(mot);
            }
        }
        if (classesEnPlus != null && !classesEnPlus.isBlank()) classes.append(' ').append(View.esc(classesEnPlus));
        if (styleEnPlus != null && !styleEnPlus.isBlank()) style.append(View.esc(styleEnPlus));
        return "class=\"" + classes + "\"" + (style.length() > 0 ? " style=\"" + style + "\"" : "");
    }

    public static String contenuBouton(String icone, String libelle, boolean sansTexte) {
        String svg = Icones.svg(icone);
        if (sansTexte && !svg.isEmpty()) return svg;
        return svg + "<span>" + View.esc(libelle) + "</span>";
    }

    public static String bouton(String cle) {
        return attributsBouton(couleurBouton(cle), null);
    }

    public static String bouton(String cle, String classesEnPlus) {
        return attributsBouton(couleurBouton(cle), classesEnPlus);
    }

    public static String contenu(String cle, String libelle) {
        return contenuBouton(iconeBouton(cle), libelle, false);
    }

    public static String styleRacine() {
        Map<String, String> vars = new TreeMap<>();
        for (String k : CONFIG.stringPropertyNames()) {
            if (!k.startsWith("couleur.")) continue;
            String nom = k.substring("couleur.".length());
            String val = CONFIG.getProperty(k).strip();
            if (NOM.matcher(nom).matches() && HEX.matcher(val).matches()) vars.put(nom, val);
        }
        if (vars.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("<style>:root{");
        vars.forEach((k, v) -> sb.append("--").append(k).append(':').append(v).append(';'));
        return sb.append("}</style>").toString();
    }
}
