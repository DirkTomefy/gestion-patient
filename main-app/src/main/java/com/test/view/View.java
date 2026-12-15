package com.test.view;

import java.beans.Introspector;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.test.service.MenuService;

public final class View {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{([\\w.]+)}");

    private View() {}

    public static String liste(String ctx, List<?> objets, List<Champ> champs) {
        return liste(ctx, objets, champs, null, "Aucun élément.");
    }

    public static String liste(String ctx, List<?> objets, List<Champ> champs,
                               List<Action> actions, String messageVide) {
        if (objets == null || objets.isEmpty()) return vide(messageVide);
        if (champs == null) champs = champsAuto(objets.get(0));
        boolean avecActions = actions != null && !actions.isEmpty();

        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"card dfw-liste\"><div class=\"table-responsive\">")
          .append("<table class=\"table table-hover align-middle mb-0\">\n<thead><tr>");
        for (Champ c : champs) {
            sb.append("<th scope=\"col\"").append(c.attributs(Champ.Affichage.LISTE, null)).append(">")
              .append(c.libelleHtml()).append("</th>");
        }
        if (avecActions) sb.append("<th scope=\"col\" class=\"dfw-col-actions text-end\"><span class=\"visually-hidden\">Actions</span></th>");
        sb.append("</tr></thead>\n<tbody>\n");

        for (Object o : objets) {
            sb.append("<tr>");
            for (Champ c : champs) {
                sb.append("<td data-label=\"").append(esc(c.getLibelle())).append('"')
                  .append(c.attributs(Champ.Affichage.LISTE, null)).append(">")
                  .append(cellule(ctx, o, c)).append("</td>");
            }
            if (avecActions) {
                sb.append("<td class=\"dfw-col-actions\">").append(actions(ctx, o, actions, true)).append("</td>");
            }
            sb.append("</tr>\n");
        }
        sb.append("</tbody>\n</table></div>\n<div class=\"card-footer dfw-total\">")
          .append(objets.size()).append(objets.size() > 1 ? " éléments" : " élément").append("</div></div>\n");
        return sb.toString();
    }

    public static String vide(String message) {
        return "<div class=\"card dfw-vide\"><div class=\"card-body\">" + Icones.svg("inbox")
                + "<p class=\"mb-0\">" + esc(message) + "</p></div></div>";
    }

    public static String fiche(String ctx, Object objet, List<Champ> champs, String titre) {
        return fiche(ctx, objet, champs, titre, null);
    }

    public static String fiche(String ctx, Object objet, List<Champ> champs,
                               String titre, List<Action> actions) {
        if (objet == null) return vide("Élément introuvable.");
        if (champs == null) champs = champsAuto(objet);

        StringBuilder sb = new StringBuilder("<article class=\"card dfw-fiche\">\n");
        if (titre != null) {
            sb.append("<div class=\"card-header dfw-fiche-titre\"><h2 class=\"h4 mb-0\">")
              .append(esc(remplacer(titre, objet).trim())).append("</h2></div>\n");
        }
        sb.append("<div class=\"card-body\"><dl class=\"dfw-fiche-liste mb-0\">\n");
        for (Champ c : champs) {
            String attrs = c.attributs(Champ.Affichage.FICHE, null);
            sb.append("<dt").append(attrs).append(">").append(c.libelleHtml()).append("</dt><dd").append(attrs).append(">")
              .append(cellule(ctx, objet, c)).append("</dd>\n");
        }
        sb.append("</dl></div>\n");
        if (actions != null && !actions.isEmpty()) {
            sb.append("<div class=\"card-footer dfw-fiche-actions\">").append(actions(ctx, objet, actions, false))
              .append("</div>\n");
        }
        return sb.append("</article>\n").toString();
    }

    public static String recherche(String ctx, String action, List<Champ> criteres,
                                   Map<String, String[]> valeurs) {
        StringBuilder sb = new StringBuilder();
        sb.append("<form class=\"card dfw-recherche\" method=\"get\" action=\"")
          .append(esc(ctx + action)).append("\" role=\"search\"><div class=\"card-body\">\n<div class=\"row g-3\">\n");

        for (Champ c : criteres) {
            String nom = c.getNomParametre();
            String attrs = c.attributs(Champ.Affichage.RECHERCHE, "col-12 col-sm-6 col-xl-3 dfw-champ");
            if (c.getType() == Champ.Type.DATE) {
                sb.append(input(attrs, c, " (du)", nom + "_min", "date", valeur(valeurs, nom + "_min")));
                sb.append(input(attrs, c, " (au)", nom + "_max", "date", valeur(valeurs, nom + "_max")));
            } else if (c.getType() == Champ.Type.SELECT) {
                String v = valeur(valeurs, nom);
                String id = "r_" + nom;
                sb.append("<div").append(attrs).append("><label class=\"form-label\" for=\"").append(id).append("\">")
                  .append(c.libelleHtml()).append("</label>")
                  .append("<select class=\"form-select\" id=\"").append(id).append("\" name=\"").append(esc(nom))
                  .append("\"><option value=\"\">Tous</option>");
                for (Map.Entry<String, String> e : c.getOptions().entrySet()) {
                    sb.append("<option value=\"").append(esc(e.getKey())).append('"')
                      .append(e.getKey().equals(v) ? " selected" : "").append('>')
                      .append(esc(e.getValue())).append("</option>");
                }
                sb.append("</select></div>\n");
            } else {
                String type = c.getType() == Champ.Type.NOMBRE ? "number" : "search";
                sb.append(input(attrs, c, "", nom, type, valeur(valeurs, nom)));
            }
        }
        sb.append("</div>\n</div><div class=\"card-footer dfw-recherche-boutons\">")
          .append("<button type=\"submit\" ").append(Ui.bouton("rechercher")).append(">").append(Ui.contenu("rechercher", "Rechercher")).append("</button>")
          .append("<a ").append(Ui.bouton("reinitialiser")).append(" href=\"").append(esc(ctx + action)).append("\">").append(Ui.contenu("reinitialiser", "Réinitialiser")).append("</a>")
          .append("</div>\n</form>\n");
        return sb.toString();
    }

    public static String formulaire(String ctx, String action, Object objet, String prefixe,
                                    List<Champ> champs, Erreurs erreurs,
                                    String libelleBouton, String urlAnnuler) {
        if (erreurs == null) erreurs = new Erreurs();
        StringBuilder sb = new StringBuilder(alerte(erreurs));
        sb.append("<form class=\"card dfw-saisie\" method=\"post\" action=\"")
          .append(esc(ctx + action)).append("\"><div class=\"card-body\">\n")
          .append(champs(objet, prefixe, champs, erreurs));

        sb.append("</div><div class=\"card-footer dfw-saisie-boutons\"><button type=\"submit\" ")
          .append(Ui.bouton(Ui.cle(libelleBouton))).append(">")
          .append(Ui.contenu(Ui.cle(libelleBouton), libelleBouton)).append("</button>");
        if (urlAnnuler != null) {
            sb.append("<a ").append(Ui.bouton("annuler")).append(" href=\"").append(esc(ctx + urlAnnuler)).append("\">")
              .append(Ui.contenu("annuler", "Annuler")).append("</a>");
        }
        return sb.append("</div>\n</form>\n").toString();
    }

    public static String alerte(Erreurs erreurs) {
        if (erreurs == null || erreurs.getGlobales().isEmpty()) return "";
        StringBuilder sb = new StringBuilder("<div class=\"alert alert-danger\" role=\"alert\"><ul class=\"mb-0\">");
        for (String e : erreurs.getGlobales()) sb.append("<li>").append(esc(e)).append("</li>");
        return sb.append("</ul></div>\n").toString();
    }

    public static String champs(Object objet, String prefixe, List<Champ> champs, Erreurs erreurs) {
        if (erreurs == null) erreurs = new Erreurs();
        StringBuilder sb = new StringBuilder();
        String groupe = null;
        boolean ouvert = false;
        for (Champ c : champs) {
            if (c.getType() == Champ.Type.CACHE) {
                Object v = objet == null ? null : valeur(objet, c.getPropriete());
                if (v != null) {
                    sb.append("<input type=\"hidden\" name=\"").append(esc(c.getNomParametre(prefixe)))
                      .append("\" value=\"").append(esc(v)).append("\">\n");
                }
                continue;
            }
            if (!java.util.Objects.equals(groupe, c.getGroupe()) || !ouvert) {
                if (ouvert) sb.append("</div></fieldset>\n");
                groupe = c.getGroupe();
                sb.append("<fieldset class=\"dfw-groupe\">");
                if (groupe != null) sb.append("<legend class=\"h5\">").append(esc(groupe)).append("</legend>");
                sb.append("<div class=\"row g-3\">\n");
                ouvert = true;
            }
            sb.append(champSaisie(objet, prefixe, c, erreurs.get(c.getPropriete())));
        }
        if (ouvert) sb.append("</div></fieldset>\n");
        return sb.toString();
    }

    private static String champSaisie(Object objet, String prefixe, Champ c, String erreur) {
        String nom = esc(c.getNomParametre(prefixe));
        String id = "f_" + c.getNomParametre().replace('.', '_');
        Object brut = objet == null || c.getType() == Champ.Type.PASSWORD ? null : valeur(objet, c.getPropriete());
        String v = brut == null ? "" : brut.toString();

        StringBuilder sb = new StringBuilder();
        sb.append("<div").append(c.attributs(Champ.Affichage.SAISIE, "col-12 col-md-6 col-xl-4 dfw-champ")).append(">")
          .append("<label class=\"form-label\" for=\"").append(id).append("\">").append(c.libelleHtml())
          .append(c.isObligatoire() ? " <abbr class=\"dfw-requis\" title=\"obligatoire\">*</abbr>" : "").append("</label>");

        StringBuilder attrs = new StringBuilder();
        attrs.append(" id=\"").append(id).append("\" name=\"").append(nom).append('"');
        if (c.isObligatoire()) attrs.append(" required");
        if (erreur != null) attrs.append(" aria-invalid=\"true\" aria-describedby=\"").append(id).append("_err\"");
        String invalide = erreur != null ? " is-invalid" : "";

        if (c.getType() == Champ.Type.SELECT) {
            sb.append("<select class=\"form-select").append(invalide).append('"').append(attrs)
              .append("><option value=\"\">Choisir…</option>");
            for (Map.Entry<String, String> e : c.getOptions().entrySet()) {
                sb.append("<option value=\"").append(esc(e.getKey())).append('"')
                  .append(e.getKey().equals(v) ? " selected" : "").append('>')
                  .append(esc(e.getValue())).append("</option>");
            }
            sb.append("</select>");
        } else {
            String type = switch (c.getType()) {
                case DATE -> "date";
                case DATE_HEURE -> "datetime-local";
                case NOMBRE -> "number";
                case PASSWORD -> "password";
                default -> "text";
            };
            sb.append("<input class=\"form-control").append(invalide).append("\" type=\"").append(type).append('"').append(attrs)
              .append(" value=\"").append(esc(v)).append('"');
            if (c.getLongueurMax() != null) sb.append(" maxlength=\"").append(c.getLongueurMax()).append('"');
            if (c.getMotif() != null) sb.append(" pattern=\"").append(esc(c.getMotif())).append('"');
            if (c.getMessageMotif() != null) sb.append(" title=\"").append(esc(c.getMessageMotif())).append('"');
            if (c.getPlaceholder() != null) sb.append(" placeholder=\"").append(esc(c.getPlaceholder())).append('"');
            if (c.isPasse()) sb.append(" min=\"1900-01-01\" max=\"").append(LocalDate.now()).append('"');
            if (c.getPas() != null) sb.append(" step=\"").append(esc(c.getPas())).append('"');
            if (c.getMinimum() != null) sb.append(" min=\"").append(esc(c.getMinimum())).append('"');
            if (c.getMaximum() != null) sb.append(" max=\"").append(esc(c.getMaximum())).append('"');
            if (c.getType() == Champ.Type.PASSWORD) sb.append(" autocomplete=\"new-password\"");
            sb.append('>');
        }
        if (erreur != null) {
            sb.append("<div class=\"invalid-feedback\" id=\"").append(id).append("_err\">").append(esc(erreur)).append("</div>");
        }
        if (c.getAide() != null) sb.append("<div class=\"form-text\">").append(esc(c.getAide())).append("</div>");
        return sb.append("</div>\n").toString();
    }

    public static String sidebar(String ctx, List<MenuService.Noeud> menus, String chemin, String query) {
        if (menus == null || menus.isEmpty()) return "";
        String courant = query == null || query.isEmpty() ? chemin : chemin + "?" + query;
        String actif = contient(menus, courant) ? courant : chemin;
        StringBuilder sb = new StringBuilder("<nav class=\"menu\" aria-label=\"Menu principal\">\n");
        noeuds(sb, ctx, menus, actif, 1);
        return sb.append("</nav>\n").toString();
    }

    private static void noeuds(StringBuilder sb, String ctx, List<MenuService.Noeud> noeuds,
                               String actif, int profondeur) {
        sb.append("<ul class=\"menu-niveau menu-niveau-").append(profondeur).append("\">\n");
        for (MenuService.Noeud n : noeuds) {
            sb.append("<li>");
            if (n.isFeuille()) {
                sb.append(lienMenu(ctx, n.href(), n.icone(), n.libelle(), actif));
            } else {
                String id = "menu-" + n.id();
                boolean ouvert = contient(n.enfants(), actif);
                sb.append("<button type=\"button\" class=\"menu-groupe").append(ouvert ? "" : " collapsed")
                  .append("\" data-bs-toggle=\"collapse\" data-bs-target=\"#").append(id)
                  .append("\" aria-expanded=\"").append(ouvert).append("\" aria-controls=\"").append(id).append("\">")
                  .append(Icones.svg(n.icone())).append("<span>").append(esc(n.libelle())).append("</span>")
                  .append("<i class=\"bi bi-chevron-down menu-chevron\" aria-hidden=\"true\"></i></button>\n")
                  .append("<div class=\"collapse").append(ouvert ? " show" : "").append("\" id=\"").append(id).append("\">");
                if (n.href() != null) sb.append(lienMenu(ctx, n.href(), null, "Vue d'ensemble", actif));
                noeuds(sb, ctx, n.enfants(), actif, profondeur + 1);
                sb.append("</div>");
            }
            sb.append("</li>\n");
        }
        sb.append("</ul>\n");
    }

    private static String lienMenu(String ctx, String href, String icone, String libelle, String actif) {
        boolean estActif = actif.equals(href);
        return "<a class=\"menu-lien" + (estActif ? " actif\" aria-current=\"page" : "") + "\" href=\""
                + esc(ctx + href) + "\">" + Icones.svg(icone) + "<span>" + esc(libelle) + "</span></a>";
    }

    private static boolean contient(List<MenuService.Noeud> noeuds, String href) {
        for (MenuService.Noeud n : noeuds) {
            if (href.equals(n.href()) || contient(n.enfants(), href)) return true;
        }
        return false;
    }

    public static Object valeur(Object objet, String chemin) {
        Object courant = objet;
        for (String p : chemin.split("\\.")) {
            if (courant == null) return null;
            courant = getter(courant, p);
        }
        return courant;
    }

    public static String texte(Object objet, Champ c) {
        Object v = valeur(objet, c.getPropriete());
        if (c.getFormat() != null) return c.getFormat().apply(v);
        if (v == null) return "";
        if (c.getOptions() != null) return c.getOptions().getOrDefault(v.toString(), v.toString());
        return formater(v);
    }

    public static String formater(Object v) {
        if (v == null) return "";
        if (v instanceof LocalDate d) return DATE.format(d);
        if (v instanceof LocalDateTime d) return DATE_HEURE.format(d);
        if (v instanceof TemporalAccessor t) return t.toString();
        if (v instanceof Boolean b) return b ? "Oui" : "Non";
        if (v instanceof Collection<?> col) return col.size() + " élément(s)";
        return v.toString();
    }

    public static String esc(Object o) {
        if (o == null) return "";
        return o.toString()
                .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    public static String remplacer(String gabarit, Object objet) {
        Matcher m = PLACEHOLDER.matcher(gabarit);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(sb, Matcher.quoteReplacement(formater(valeur(objet, m.group(1)))));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String cellule(String ctx, Object o, Champ c) {
        String t = texte(o, c);
        if (t.isEmpty()) return "<span class=\"dfw-nul\">&mdash;</span>";
        if (c.getLien() != null) {
            return "<a href=\"" + esc(ctx + url(c.getLien(), o)) + "\">" + esc(t) + "</a>";
        }
        return esc(t);
    }

    private static String actions(String ctx, Object o, List<Action> actions, boolean compact) {
        StringBuilder sb = new StringBuilder("<div class=\"dfw-actions\">");
        for (Action a : actions) {
            String attrs = a.attributs(compact);
            String href = esc(ctx + url(a.getUrl(), o));
            if (a.isPost() && a.getConfirmation() != null) {
                sb.append("<button type=\"button\" ").append(attrs)
                  .append(" data-bs-toggle=\"modal\" data-bs-target=\"#dfw-confirmation\"")
                  .append(" data-dfw-action=\"").append(href).append('"')
                  .append(" data-dfw-champ=\"").append(esc(a.getChampId())).append('"')
                  .append(" data-dfw-valeur=\"").append(esc(formater(valeur(o, a.getChampId())))).append('"')
                  .append(" data-dfw-message=\"").append(esc(remplacer(a.getConfirmation(), o))).append('"')
                  .append(" data-dfw-libelle=\"").append(esc(a.getLibelle())).append("\">")
                  .append(a.contenu(compact)).append("</button>");
            } else if (a.isPost()) {
                sb.append("<form method=\"post\" action=\"").append(href).append("\">")
                  .append("<input type=\"hidden\" name=\"").append(esc(a.getChampId()))
                  .append("\" value=\"").append(esc(formater(valeur(o, a.getChampId())))).append("\">")
                  .append("<button type=\"submit\" ").append(attrs).append(">")
                  .append(a.contenu(compact)).append("</button></form>");
            } else {
                sb.append("<a ").append(attrs).append(" href=\"").append(href).append("\">")
                  .append(a.contenu(compact)).append("</a>");
            }
        }
        return sb.append("</div>").toString();
    }

    private static String url(String gabarit, Object objet) {
        Matcher m = PLACEHOLDER.matcher(gabarit);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            Object v = valeur(objet, m.group(1));
            String enc = java.net.URLEncoder.encode(v == null ? "" : v.toString(),
                    java.nio.charset.StandardCharsets.UTF_8);
            m.appendReplacement(sb, Matcher.quoteReplacement(enc));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String input(String attrs, Champ c, String suffixe, String nom, String type, String valeur) {
        String id = "r_" + nom;
        return "<div" + attrs + "><label class=\"form-label\" for=\"" + esc(id) + "\">" + Icones.svg(c.getIcone())
                + "<span>" + esc(c.getLibelle() + suffixe) + "</span></label>"
                + "<input class=\"form-control\" type=\"" + type + "\" id=\"" + esc(id) + "\" name=\"" + esc(nom)
                + "\" value=\"" + esc(valeur) + "\""
                + (c.getPlaceholder() != null ? " placeholder=\"" + esc(c.getPlaceholder()) + "\"" : "")
                + "></div>\n";
    }

    private static String valeur(Map<String, String[]> valeurs, String nom) {
        if (valeurs == null) return "";
        String[] v = valeurs.get(nom);
        return v == null || v.length == 0 ? "" : v[0];
    }

    private static Object getter(Object o, String propriete) {
        String suffixe = Character.toUpperCase(propriete.charAt(0)) + propriete.substring(1);
        for (String prefixe : new String[] { "get", "is" }) {
            try {
                Method m = o.getClass().getMethod(prefixe + suffixe);
                return m.invoke(o);
            } catch (NoSuchMethodException ignored) {
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Lecture impossible de " + propriete, e);
            }
        }
        throw new IllegalArgumentException(
                "Propriété inconnue '" + propriete + "' sur " + o.getClass().getSimpleName());
    }

    private static List<Champ> champsAuto(Object o) {
        List<Champ> champs = new ArrayList<>();
        for (Method m : o.getClass().getMethods()) {
            if (m.getParameterCount() != 0 || m.getDeclaringClass() == Object.class) continue;
            String n = m.getName();
            String prop;
            if (n.startsWith("get") && n.length() > 3) prop = n.substring(3);
            else if (n.startsWith("is") && n.length() > 2
                    && (m.getReturnType() == boolean.class || m.getReturnType() == Boolean.class)) prop = n.substring(2);
            else continue;
            Class<?> t = m.getReturnType();
            boolean simple = t.isPrimitive() || t.isEnum() || Number.class.isAssignableFrom(t)
                    || t == String.class || t == Boolean.class || TemporalAccessor.class.isAssignableFrom(t);
            if (!simple || "motDePasse".equals(Introspector.decapitalize(prop))) continue;
            prop = Introspector.decapitalize(prop);
            champs.add(Champ.of(prop, libelleAuto(prop)));
        }
        champs.sort((a, b) -> "id".equals(a.getPropriete()) ? -1
                : "id".equals(b.getPropriete()) ? 1 : 0);
        return champs;
    }

    private static String libelleAuto(String prop) {
        String s = prop.replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase();
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
