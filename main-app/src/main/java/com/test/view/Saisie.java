package com.test.view;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.List;

public final class Saisie {
    private Saisie() {}

    public static void nettoyer(Object objet, List<Champ> champs) {
        for (Champ c : champs) {
            if (!c.isSaisiParObjet() || c.getPropriete().contains(".")) continue;
            Object v = View.valeur(objet, c.getPropriete());
            if (v instanceof String s) {
                String propre = s.strip().replaceAll("\\s+", " ");
                ecrire(objet, c.getPropriete(), propre.isEmpty() ? null : propre);
            }
        }
    }

    public static Erreurs valider(Object objet, List<Champ> champs) {
        return valider(objet, champs, new Erreurs());
    }

    public static Erreurs valider(Object objet, List<Champ> champs, Erreurs erreurs) {
        for (Champ c : champs) {
            if (!c.isSaisiParObjet() || c.getType() == Champ.Type.CACHE) continue;
            String p = c.getPropriete();
            Object v = View.valeur(objet, p);
            String texte = v == null ? "" : v.toString();

            if (texte.isBlank()) {
                if (c.isObligatoire()) erreurs.ajouter(p, c.getLibelle() + " est obligatoire.");
                continue;
            }
            if (c.getLongueurMax() != null && texte.length() > c.getLongueurMax()) {
                erreurs.ajouter(p, c.getLibelle() + " : " + c.getLongueurMax() + " caractères maximum.");
            }
            if (c.getMotif() != null && !texte.matches(c.getMotif())) {
                erreurs.ajouter(p, c.getMessageMotif() != null ? c.getMessageMotif()
                        : c.getLibelle() + " : format invalide.");
            }
            if (c.getOptions() != null && !c.getOptions().containsKey(texte)) {
                erreurs.ajouter(p, c.getLibelle() + " : valeur non autorisée.");
            }
            if (c.isPasse() && v instanceof LocalDate d && d.isAfter(LocalDate.now())) {
                erreurs.ajouter(p, c.getLibelle() + " ne peut pas être dans le futur.");
            }
        }
        return erreurs;
    }

    private static void ecrire(Object objet, String propriete, String valeur) {
        String nom = "set" + Character.toUpperCase(propriete.charAt(0)) + propriete.substring(1);
        try {
            Method m = objet.getClass().getMethod(nom, String.class);
            m.invoke(objet, valeur);
        } catch (NoSuchMethodException e) {
            return;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Écriture impossible de " + propriete, e);
        }
    }
}
