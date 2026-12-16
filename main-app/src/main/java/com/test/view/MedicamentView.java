package com.test.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class MedicamentView {
    private MedicamentView() {}

    public static final List<Champ> COLONNES = List.of(
            Champ.of("libelle", "Médicament").icone("capsule").lien("/medicaments/fiche?id={id}"),
            Champ.of("type.libelle", "Type").icone("tag"));

    public static final List<Champ> FICHE = List.of(
            Champ.of("id", "Identifiant").icone("hash").style(Champ.Affichage.FICHE, "color:var(--gris)"),
            Champ.of("libelle", "Libellé").icone("capsule"),
            Champ.of("type.libelle", "Type").icone("tag"));

    public static List<Champ> saisie(Map<String, String> types) {
        return List.of(
                Champ.cache("id"),
                Champ.of("libelle", "Libellé").icone("capsule").obligatoire().max(150)
                        .placeholder("ex : Paracétamol 500 mg"),
                Champ.of("typeId", "Type").icone("tag").options(types).obligatoire());
    }

    public static List<Action> actions(boolean isMedecin, boolean avecVoir) {
        List<Action> a = new ArrayList<>();
        if (avecVoir) a.add(Action.lien("Voir", "/medicaments/fiche?id={id}"));
        if (isMedecin) {
            a.add(Action.lien("Modifier", "/medicaments/edit?id={id}"));
            a.add(Action.post("Supprimer", "/medicaments/delete", "id")
                    .confirmer("Le médicament {libelle} sera supprimé définitivement."));
        }
        return a;
    }
}
