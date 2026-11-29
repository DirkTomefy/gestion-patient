package com.test.view;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PatientView {
    private PatientView() {}

    public static final Map<String, String> SEXES = ordonne("M", "Masculin", "F", "Féminin");

    public static final String[] SITUATIONS = { "Célibataire", "Marié(e)", "Divorcé(e)", "Veuf(ve)" };

    public static final List<Champ> COLONNES = List.of(
            Champ.of("nom", "Nom").icone("user").lien("/patients/fiche?id={id}"),
            Champ.of("prenom", "Prénom(s)"),
            Champ.of("sexe", "Sexe").options(SEXES),
            Champ.of("dateNaissance", "Date de naissance").icone("calendar").type(Champ.Type.DATE),
            Champ.of("lieuNaissance", "Lieu de naissance").icone("map-pin"),
            Champ.of("nationalite", "Nationalité").icone("flag"),
            Champ.of("cin", "CIN").icone("id-card")
                    .classe(Champ.Affichage.LISTE, "dfw-mono"));

    public static final List<Champ> FICHE = List.of(
            Champ.of("id", "Identifiant").icone("hash").style(Champ.Affichage.FICHE, "color:var(--gris)"),
            Champ.of("nom", "Nom").icone("user"),
            Champ.of("prenom", "Prénom(s)"),
            Champ.of("sexe", "Sexe").options(SEXES),
            Champ.of("dateNaissance", "Date de naissance").icone("calendar").type(Champ.Type.DATE),
            Champ.of("lieuNaissance", "Lieu de naissance").icone("map-pin"),
            Champ.of("situationMatrimoniale", "Situation matrimoniale").icone("heart"),
            Champ.of("nationalite", "Nationalité").icone("flag"),
            Champ.of("cin", "N° CIN").icone("id-card"),
            Champ.of("login", "Login").icone("key"),
            Champ.of("role.libelle", "Type d'utilisateur"));

    public static final List<Champ> CRITERES = List.of(
            Champ.of("texte", "Nom / prénom").icone("search").placeholder("ex : Rasoa"),
            Champ.of("sexe", "Sexe").options(SEXES),
            Champ.of("cin", "CIN").icone("id-card"),
            Champ.of("nationalite", "Nationalité").icone("flag"),
            Champ.of("dateNaissance", "Né(e)").type(Champ.Type.DATE));

    public static final String LETTRES = "[\\p{L}][\\p{L} '\\-]*";

    public static final List<Champ> SAISIE = List.of(
            Champ.cache("id"),
            Champ.of("nom", "Nom").icone("user").groupe("État civil").obligatoire().max(100)
                    .motif(LETTRES, "Le nom ne doit contenir que des lettres, espaces, - ou '."),
            Champ.of("prenom", "Prénom(s)").groupe("État civil").max(150)
                    .motif(LETTRES, "Le prénom ne doit contenir que des lettres, espaces, - ou '."),
            Champ.of("sexe", "Sexe").groupe("État civil").options(SEXES).obligatoire(),
            Champ.of("dateNaissance", "Date de naissance").icone("calendar").groupe("État civil")
                    .type(Champ.Type.DATE).obligatoire().passe(),
            Champ.of("lieuNaissance", "Lieu de naissance").icone("map-pin").groupe("État civil").max(150),
            Champ.of("situationMatrimoniale", "Situation matrimoniale").icone("heart").groupe("État civil")
                    .options(SITUATIONS),
            Champ.of("nationalite", "Nationalité").icone("flag").groupe("État civil").max(80)
                    .motif(LETTRES, "La nationalité ne doit contenir que des lettres."),
            Champ.of("cin", "N° CIN").icone("id-card").groupe("État civil").max(20)
                    .motif("[0-9]{12}", "Le CIN doit contenir exactement 12 chiffres.")
                    .placeholder("12 chiffres"),
            Champ.of("login", "Login").icone("key").groupe("Compte utilisateur (facultatif)").max(50)
                    .motif("[A-Za-z0-9._\\-]{3,50}", "Login : 3 à 50 caractères (lettres, chiffres, . _ -)."),
            Champ.of("motDePasse", "Mot de passe").icone("lock").groupe("Compte utilisateur (facultatif)")
                    .type(Champ.Type.PASSWORD).parametre("motDePasse")
                    .aide("6 caractères minimum. Vide = inchangé en modification."));

    public static List<Action> actions(boolean isMedecin, boolean avecVoir) {
        List<Action> a = new ArrayList<>();
        if (avecVoir) a.add(Action.lien("Voir", "/patients/fiche?id={id}"));
        if (isMedecin) {
            a.add(Action.lien("Modifier", "/patients/edit?id={id}"));
            a.add(Action.post("Supprimer", "/patients/delete", "id")
                    .confirmer("Le dossier de {nom} {prenom} sera supprimé définitivement."));
        }
        return a;
    }

    private static Map<String, String> ordonne(String... kv) {
        Map<String, String> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put(kv[i], kv[i + 1]);
        return m;
    }
}
