package com.test.view;

import java.util.List;
import java.util.Map;

import com.test.model.Parametre;
import com.test.service.ConsultationService;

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
                        .type(Champ.Type.DATE_HEURE).obligatoire(),
                Champ.of("pouls", "Pouls (battements/min)").icone("heart-pulse").groupe(MESURES)
                        .type(Champ.Type.NOMBRE).obligatoire()
                        .bornes(String.valueOf(ConsultationService.POULS_MIN), String.valueOf(ConsultationService.POULS_MAX)),
                Champ.of("temperature", "Température (°C)").icone("thermometer-half").groupe(MESURES)
                        .type(Champ.Type.NOMBRE).obligatoire().pas("0.1")
                        .bornes(ConsultationService.TEMPERATURE_MIN.toString(), ConsultationService.TEMPERATURE_MAX.toString()),
                Champ.of("tensionSystolique", "Tension systolique (cmHg)").icone("activity").groupe(MESURES)
                        .type(Champ.Type.NOMBRE).obligatoire().pas("0.1").placeholder("ex : 12")
                        .bornes(ConsultationService.SYSTOLIQUE_MIN.toString(), ConsultationService.SYSTOLIQUE_MAX.toString()),
                Champ.of("tensionDiastolique", "Tension diastolique (cmHg)").icone("activity").groupe(MESURES)
                        .type(Champ.Type.NOMBRE).obligatoire().pas("0.1").placeholder("ex : 8")
                        .bornes(ConsultationService.DIASTOLIQUE_MIN.toString(), ConsultationService.DIASTOLIQUE_MAX.toString()),
                Champ.of("poids", "Poids (kg)").icone("speedometer2").groupe(MESURES)
                        .type(Champ.Type.NOMBRE).obligatoire().pas("0.1")
                        .bornes(ConsultationService.POIDS_MIN.toString(), ConsultationService.POIDS_MAX.toString()));
    }

    public static final List<Champ> COLONNES = List.of(
            Champ.of("dateHeure", "Date").icone("calendar").lien("/consultations/fiche?id={id}"),
            Champ.of("patient.nomComplet", "Patient").icone("user").lien("/patients/fiche?id={patient.id}"),
            Champ.of("etablissement.nom", "Établissement").icone("hospital"),
            Champ.of("medecin.nomComplet", "Médecin").icone("person-badge"));

    public static final List<Champ> FICHE = List.of(
            Champ.of("dateHeure", "Date et heure").icone("calendar"),
            Champ.of("patient.nomComplet", "Patient").icone("user").lien("/patients/fiche?id={patient.id}"),
            Champ.of("medecin.nomComplet", "Médecin").icone("person-badge").format(v -> v == null ? "" : "Dr " + v),
            Champ.of("etablissement.nom", "Établissement").icone("hospital"),
            Champ.of("parametre.pouls", "Pouls").icone("heart-pulse").format(v -> unite(v, "battements/min")),
            Champ.of("parametre.temperature", "Température").icone("thermometer-half").format(v -> unite(v, "°C")),
            Champ.of("parametre", "Tension").icone("activity")
                    .format(v -> v instanceof Parametre p ? p.getTension() + " cmHg" : ""),
            Champ.of("parametre.poids", "Poids").icone("speedometer2").format(v -> unite(v, "kg")));

    public static final List<Champ> DETAIL = List.of(
            Champ.of("medecin.nomComplet", "Médecin").icone("person-badge").format(v -> v == null ? "" : "Dr " + v),
            Champ.of("etablissement.nom", "Établissement").icone("hospital"),
            Champ.of("etablissement.adresse", "Adresse").icone("map-pin"),
            Champ.of("parametre.pouls", "Pouls").icone("heart-pulse").format(v -> unite(v, "battements/min")),
            Champ.of("parametre.temperature", "Température").icone("thermometer-half").format(v -> unite(v, "°C")),
            Champ.of("parametre", "Tension").icone("activity")
                    .format(v -> v instanceof Parametre p ? p.getTension() + " cmHg" : ""),
            Champ.of("parametre.poids", "Poids").icone("speedometer2").format(v -> unite(v, "kg")));

    public static final List<Champ> LIGNES = List.of(
            Champ.of("medicament.libelle", "Médicament").icone("capsule"),
            Champ.of("posologie", "Posologie"),
            Champ.of("nbJours", "Durée").icone("calendar").format(v -> unite(v, "jour(s)")));

    public static List<Action> actions() {
        return List.of(Action.lien("Voir", "/consultations/fiche?id={id}"));
    }

    private static String unite(Object v, String unite) {
        return v == null ? "" : View.formater(v) + " " + unite;
    }
}
