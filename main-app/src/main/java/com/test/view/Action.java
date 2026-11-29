package com.test.view;

public final class Action {
    private final String libelle;
    private final String url;
    private final boolean post;
    private final String champId;
    private String confirmation;
    private String cle;
    private String couleur;
    private String icone;
    private boolean sansTexte;
    private boolean avecTexte;
    private String classe;
    private String style;

    private Action(String libelle, String url, boolean post, String champId) {
        this.libelle = libelle;
        this.url = url;
        this.post = post;
        this.champId = champId;
        this.cle = Ui.cle(libelle);
    }

    public static Action lien(String libelle, String url) {
        return new Action(libelle, url, false, null);
    }

    public static Action post(String libelle, String url, String champId) {
        return new Action(libelle, url, true, champId);
    }

    public Action confirmer(String message) { this.confirmation = message; return this; }
    public Action cle(String cle) { this.cle = cle; return this; }
    public Action couleur(String couleur) { this.couleur = couleur; return this; }
    public Action icone(String icone) { this.icone = icone; return this; }
    public Action sansTexte() { this.sansTexte = true; return this; }
    public Action avecTexte() { this.avecTexte = true; return this; }
    public Action classe(String classe) { this.classe = classe; return this; }
    public Action style(String style) { this.style = style; return this; }
    public Action primary() { return couleur("primaire"); }
    public Action danger() { return couleur("danger"); }

    public String getLibelle() { return libelle; }
    public String getUrl() { return url; }
    public boolean isPost() { return post; }
    public String getChampId() { return champId; }
    public String getConfirmation() { return confirmation; }
    public String getCle() { return cle; }

    public String getCouleur() {
        return couleur != null ? couleur : Ui.couleurBouton(cle);
    }

    public String getIcone() {
        return icone != null ? icone : Ui.iconeBouton(cle);
    }

    private boolean iconeSeule(boolean compact) {
        return (sansTexte || compact && !avecTexte) && Icones.existe(getIcone());
    }

    public String attributs(boolean compact) {
        boolean seule = iconeSeule(compact);
        String extra = (compact ? "btn-sm" : "") + (seule ? " btn-icone" : "") + (classe == null ? "" : " " + classe);
        String attrs = Ui.attributsBouton(getCouleur(), extra, style);
        return seule ? attrs + " title=\"" + View.esc(libelle) + "\" aria-label=\"" + View.esc(libelle) + "\"" : attrs;
    }

    public String contenu(boolean compact) {
        return Ui.contenuBouton(getIcone(), libelle, iconeSeule(compact));
    }
}
