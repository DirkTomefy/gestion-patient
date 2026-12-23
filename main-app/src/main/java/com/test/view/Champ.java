package com.test.view;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public final class Champ {
    public enum Type { TEXTE, NOMBRE, DATE, DATE_HEURE, SELECT, PASSWORD, CACHE }

    public enum Affichage { LISTE, FICHE, SAISIE, RECHERCHE }

    private final String propriete;
    private final String libelle;
    private Type type = Type.TEXTE;
    private Map<String, String> options;
    private Function<Object, String> format;
    private String lien;
    private String placeholder;
    private String parametre;
    private String groupe;
    private String aide;
    private boolean obligatoire;
    private Integer longueurMax;
    private String motif;
    private String messageMotif;
    private boolean passe;
    private String pas;
    private String minimum;
    private String maximum;
    private String icone;
    private String classe;
    private String style;
    private final Map<Affichage, String> classes = new EnumMap<>(Affichage.class);
    private final Map<Affichage, String> styles = new EnumMap<>(Affichage.class);

    private Champ(String propriete, String libelle) {
        this.propriete = propriete;
        this.libelle = libelle;
    }

    public static Champ of(String propriete, String libelle) {
        return new Champ(propriete, libelle);
    }

    public static Champ cache(String propriete) {
        return new Champ(propriete, "").type(Type.CACHE);
    }

    public Champ type(Type type) { this.type = type; return this; }

    public Champ options(Map<String, String> options) {
        this.options = new LinkedHashMap<>(options);
        this.type = Type.SELECT;
        return this;
    }

    public Champ options(String... valeurs) {
        Map<String, String> m = new LinkedHashMap<>();
        for (String v : valeurs) m.put(v, v);
        return options(m);
    }

    public Champ format(Function<Object, String> format) { this.format = format; return this; }
    public Champ lien(String lien) { this.lien = lien; return this; }
    public Champ placeholder(String placeholder) { this.placeholder = placeholder; return this; }
    public Champ parametre(String parametre) { this.parametre = parametre; return this; }
    public Champ groupe(String groupe) { this.groupe = groupe; return this; }
    public Champ aide(String aide) { this.aide = aide; return this; }
    public Champ obligatoire() { this.obligatoire = true; return this; }
    public Champ max(int longueurMax) { this.longueurMax = longueurMax; return this; }
    public Champ passe() { this.passe = true; return this; }
    public Champ pas(String pas) { this.pas = pas; return this; }
    public Champ bornes(String minimum, String maximum) { this.minimum = minimum; this.maximum = maximum; return this; }
    public Champ icone(String icone) { this.icone = icone; return this; }
    public Champ classe(String classe) { this.classe = classe; return this; }
    public Champ style(String style) { this.style = style; return this; }
    public Champ classe(Affichage affichage, String classe) { classes.put(affichage, classe); return this; }
    public Champ style(Affichage affichage, String style) { styles.put(affichage, style); return this; }

    public Champ motif(String regex, String message) {
        this.motif = regex;
        this.messageMotif = message;
        return this;
    }

    public String getPropriete() { return propriete; }
    public String getLibelle() { return libelle; }
    public Type getType() { return type; }
    public Map<String, String> getOptions() { return options; }
    public Function<Object, String> getFormat() { return format; }
    public String getLien() { return lien; }
    public String getPlaceholder() { return placeholder; }
    public String getGroupe() { return groupe; }
    public String getAide() { return aide; }
    public boolean isObligatoire() { return obligatoire; }
    public Integer getLongueurMax() { return longueurMax; }
    public String getMotif() { return motif; }
    public String getMessageMotif() { return messageMotif; }
    public boolean isPasse() { return passe; }
    public String getPas() { return pas; }
    public String getMinimum() { return minimum; }
    public String getMaximum() { return maximum; }
    public String getIcone() { return icone; }

    public String getClasse(Affichage affichage) {
        return joindre(classe, classes.get(affichage), " ");
    }

    public String getStyle(Affichage affichage) {
        return joindre(style, styles.get(affichage), ";");
    }

    public String attributs(Affichage affichage, String classeBase) {
        String c = joindre(classeBase, getClasse(affichage), " ");
        String st = getStyle(affichage);
        return (c == null ? "" : " class=\"" + View.esc(c) + "\"")
                + (st == null ? "" : " style=\"" + View.esc(st) + "\"");
    }

    public String libelleHtml() {
        return Icones.svg(icone) + "<span>" + View.esc(libelle) + "</span>";
    }

    private static String joindre(String a, String b, String sep) {
        boolean va = a != null && !a.isBlank();
        boolean vb = b != null && !b.isBlank();
        if (va && vb) return a + sep + b;
        return va ? a : vb ? b : null;
    }

    public boolean isSaisiParObjet() {
        return type != Type.PASSWORD && parametre == null;
    }

    public String getNomParametre() {
        return parametre != null ? parametre : propriete.replace('.', '_');
    }

    public String getNomParametre(String prefixe) {
        if (parametre != null || prefixe == null || prefixe.isEmpty()) return getNomParametre();
        return prefixe + "." + propriete;
    }
}
