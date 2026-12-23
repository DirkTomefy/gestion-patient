package com.test.view;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.test.form.MesureSaisie;
import com.test.model.Consultation;
import com.test.model.ConsultationFille;
import com.test.model.Ordonnance;
import com.test.model.Parametre;

public final class ConsultationView {
    private ConsultationView() {}

    private static final String CHOIX = "Patient et établissement";
    private static final String MESURES = "Paramètres";

    public static List<Champ> saisie(Map<String, String> patients, Map<String, String> etablissements) {
        return List.of(
                Champ.of("patientId", "Patient").icone("user").groupe(CHOIX).options(patients).obligatoire(),
                Champ.of("etablissementId", "Établissement").icone("hospital").groupe(CHOIX)
                        .options(etablissements).obligatoire(),
                Champ.of("dateHeure", "Date et heure").icone("calendar").groupe(CHOIX)
                        .type(Champ.Type.DATE_HEURE).obligatoire());
    }

    public static String mesures(List<Parametre> types, List<MesureSaisie> mesures, Erreurs erreurs) {
        if (erreurs == null) erreurs = new Erreurs();
        StringBuilder sb = new StringBuilder("<fieldset class=\"dfw-groupe\"><legend class=\"h5\">")
                .append(View.esc(MESURES)).append("</legend><div class=\"row g-3\">\n");
        for (int i = 0; i < types.size(); i++) {
            Parametre type = types.get(i);
            String prefixe = "mesures[" + i + "]";
            sb.append("<input type=\"hidden\" name=\"").append(prefixe).append(".parametreId\" value=\"")
              .append(type.getId()).append("\">\n");
            Champ c = Champ.of("valeur", type.getLibelle() + " (" + type.getUnite() + ")")
                    .icone(type.getIcone()).type(Champ.Type.NOMBRE).parametre(prefixe + ".valeur")
                    .pas(type.getPas())
                    .bornes(Parametre.court(type.getValeurMin()), Parametre.court(type.getValeurMax()));
            if (type.isObligatoire()) c.obligatoire();
            sb.append(View.champSaisie(saisiePour(type, mesures), null, c, erreurs.get(type.getCode())));
        }
        return sb.append("</div></fieldset>\n").toString();
    }

    private static MesureSaisie saisiePour(Parametre type, List<MesureSaisie> mesures) {
        if (mesures != null) {
            for (MesureSaisie m : mesures) {
                if (type.getId().equals(m.getParametreId())) return m;
            }
        }
        return new MesureSaisie(type.getId());
    }

    public static final List<Champ> COLONNES = List.of(
            Champ.of("dateHeure", "Date").icone("calendar").lien("/consultations/fiche?id={id}"),
            Champ.of("patient.nomComplet", "Patient").icone("user").lien("/patients/fiche?id={patient.id}"),
            Champ.of("etablissement.nom", "Établissement").icone("hospital"),
            Champ.of("medecin.nomComplet", "Médecin").icone("person-badge"));

    public static List<Champ> fiche(Consultation c) {
        List<Champ> l = new ArrayList<>(List.of(
                Champ.of("dateHeure", "Date et heure").icone("calendar"),
                Champ.of("patient.nomComplet", "Patient").icone("user").lien("/patients/fiche?id={patient.id}"),
                Champ.of("medecin.nomComplet", "Médecin").icone("person-badge").format(v -> v == null ? "" : "Dr " + v),
                Champ.of("etablissement.nom", "Établissement").icone("hospital")));
        l.addAll(filles(c));
        return l;
    }

    public static List<Champ> detail(Consultation c) {
        List<Champ> l = new ArrayList<>(List.of(
                Champ.of("medecin.nomComplet", "Médecin").icone("person-badge").format(v -> v == null ? "" : "Dr " + v),
                Champ.of("etablissement.nom", "Établissement").icone("hospital"),
                Champ.of("etablissement.adresse", "Adresse").icone("map-pin")));
        l.addAll(filles(c));
        return l;
    }

    public static List<Champ> filles(Consultation c) {
        List<ConsultationFille> tries = new ArrayList<>(c.getFilles());
        tries.sort(Comparator.comparingInt((ConsultationFille p) -> p.getParametre().getOrdre())
                .thenComparing(p -> p.getParametre().getId()));
        ConsultationFille systolique = parCode(tries, Parametre.TENSION_SYSTOLIQUE);
        ConsultationFille diastolique = parCode(tries, Parametre.TENSION_DIASTOLIQUE);
        boolean tension = systolique != null && diastolique != null;

        List<Champ> champs = new ArrayList<>();
        for (ConsultationFille p : tries) {
            if (tension && p == diastolique) continue;
            if (tension && p == systolique) {
                String texte = Parametre.court(systolique.getValeur()) + "/"
                        + Parametre.court(diastolique.getValeur()) + " " + systolique.getParametre().getUnite();
                champs.add(Champ.of("id", "Tension").icone(systolique.getParametre().getIcone()).format(v -> texte));
                continue;
            }
            String texte = p.getTexte();
            champs.add(Champ.of("id", p.getParametre().getLibelle()).icone(p.getParametre().getIcone())
                    .format(v -> texte));
        }
        return champs;
    }

    private static ConsultationFille parCode(List<ConsultationFille> filles, String code) {
        for (ConsultationFille p : filles) {
            if (code.equals(p.getCode())) return p;
        }
        return null;
    }

    public static final List<Champ> SAISIE_ORDONNANCE = List.of(
            Champ.of("dateHeure", "Date et heure de l'ordonnance").icone("calendar")
                    .type(Champ.Type.DATE_HEURE).obligatoire());

    public static String prescription(Ordonnance o) {
        String medecin = o.getMedecin() == null ? "" : " par Dr " + o.getMedecin().getNomComplet();
        return "Prescrite le " + View.formater(o.getDateHeure()) + medecin;
    }

    public static final List<Champ> LIGNES = List.of(
            Champ.of("medicament.libelle", "Médicament").icone("capsule"),
            Champ.of("medicament.type.libelle", "Type").icone("tag"),
            Champ.of("posologie", "Posologie"),
            Champ.of("nbJours", "Durée").icone("calendar").format(v -> unite(v, "jour(s)")));

    public static List<Action> actions() {
        return List.of(Action.lien("Voir", "/consultations/fiche?id={id}"));
    }

    private static String unite(Object v, String unite) {
        return v == null ? "" : View.formater(v) + " " + unite;
    }
}
