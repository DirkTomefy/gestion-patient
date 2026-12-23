<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.test.form.LigneSaisie" %>
<%@ page import="com.test.form.OrdonnanceSaisie" %>
<%@ page import="com.test.model.Consultation" %>
<%@ page import="com.test.view.Champ" %>
<%@ page import="com.test.view.Erreurs" %>
<%@ page import="com.test.view.Icones" %>
<%@ page import="com.test.view.Ui" %>
<%@ page import="com.test.view.View" %>
<%@ include file="_esc.jspf" %>
<%!
    private static String ligne(String i, LigneSaisie l, Map<String, String> medicaments) {
        String choisi = l == null || l.getMedicamentId() == null ? "" : String.valueOf(l.getMedicamentId());
        StringBuilder sb = new StringBuilder("<tr>");
        sb.append("<td><select class=\"form-select\" name=\"lignes[").append(i)
          .append("].medicamentId\" aria-label=\"Médicament\"><option value=\"\">Choisir…</option>");
        for (Map.Entry<String, String> m : medicaments.entrySet()) {
            sb.append("<option value=\"").append(esc(m.getKey())).append('"')
              .append(m.getKey().equals(choisi) ? " selected" : "").append('>').append(esc(m.getValue())).append("</option>");
        }
        sb.append("</select></td>");
        sb.append("<td><input class=\"form-control\" type=\"text\" maxlength=\"255\" name=\"lignes[").append(i)
          .append("].posologie\" aria-label=\"Posologie\" placeholder=\"ex : 1 comprimé matin et soir\" value=\"")
          .append(esc(l == null ? null : l.getPosologie())).append("\"></td>");
        sb.append("<td><input class=\"form-control\" type=\"number\" min=\"1\" max=\"365\" name=\"lignes[").append(i)
          .append("].nbJours\" aria-label=\"Nombre de jours\" value=\"")
          .append(esc(l == null ? null : l.getNbJours())).append("\"></td>");
        sb.append("<td class=\"text-end\"><button type=\"button\" ")
          .append(Ui.attributsBouton("danger contour", "btn-sm btn-icone"))
          .append(" data-retirer-ligne title=\"Retirer\" aria-label=\"Retirer le médicament\">")
          .append(Icones.svg("trash")).append("</button></td>");
        return sb.append("</tr>").toString();
    }
%>
<%
    Consultation consultation = (Consultation) request.getAttribute("consultation");
    OrdonnanceSaisie saisie = (OrdonnanceSaisie) request.getAttribute("saisie");
    @SuppressWarnings("unchecked")
    List<LigneSaisie> lignes = (List<LigneSaisie>) request.getAttribute("lignes");
    @SuppressWarnings("unchecked")
    List<Champ> champs = (List<Champ>) request.getAttribute("champs");
    @SuppressWarnings("unchecked")
    Map<String, String> medicaments = (Map<String, String>) request.getAttribute("medicaments");
    Erreurs erreurs = (Erreurs) request.getAttribute("erreurs");
    String pageTitle = "Nouvelle ordonnance";
%>
<%@ include file="_header.jspf" %>
<div class="page-head">
    <h1>Nouvelle ordonnance</h1>
</div>

<p class="text-secondary">
    Consultation de <strong><%= esc(consultation.getPatient().getNomComplet()) %></strong>
    du <%= esc(View.formater(consultation.getDateHeure())) %>
    — <%= esc(consultation.getEtablissement().getNom()) %>
</p>

<%= View.alerte(erreurs) %>
<form class="card dfw-saisie" method="post" action="<%= ctx %>/ordonnances/save">
    <input type="hidden" name="ordonnance.consultationId" value="<%= consultation.getId() %>">
    <div class="card-body">
        <%= View.champs(saisie, "ordonnance", champs, erreurs) %>

        <fieldset class="dfw-groupe">
            <legend class="h5">Médicaments</legend>
            <div class="table-responsive">
                <table class="table align-middle mb-2">
                    <thead><tr><th>Médicament</th><th>Posologie</th><th style="width:9rem">Nombre de jours</th><th></th></tr></thead>
                    <tbody data-lignes>
                    <% for (int i = 0; i < lignes.size(); i++) { %>
                        <%= ligne(String.valueOf(i), lignes.get(i), medicaments) %>
                    <% } %>
                    </tbody>
                </table>
            </div>
            <button type="button" <%= Ui.attributsBouton("neutre contour", null) %> data-ajouter-ligne>
                <%= Icones.svg("plus") %><span>Ajouter un médicament</span>
            </button>
            <div class="form-text">Une ligne laissée vide est ignorée.</div>
            <template id="modele-ligne"><%= ligne("__i__", null, medicaments) %></template>
        </fieldset>
    </div>
    <div class="card-footer dfw-saisie-boutons">
        <button type="submit" <%= Ui.bouton("enregistrer") %>><%= Ui.contenu("enregistrer", "Enregistrer l'ordonnance") %></button>
        <a <%= Ui.bouton("annuler") %> href="<%= ctx %>/consultations/fiche?id=<%= consultation.getId() %>"><%= Ui.contenu("annuler", "Plus tard") %></a>
    </div>
</form>

<script>
(function () {
    "use strict";
    var corps = document.querySelector("[data-lignes]");
    var modele = document.getElementById("modele-ligne");
    var suivant = corps.children.length;
    document.querySelector("[data-ajouter-ligne]").addEventListener("click", function () {
        corps.insertAdjacentHTML("beforeend", modele.innerHTML.replace(/__i__/g, String(suivant++)));
    });
    corps.addEventListener("click", function (e) {
        var bouton = e.target.closest("[data-retirer-ligne]");
        if (bouton) bouton.closest("tr").remove();
    });
})();
</script>


<%@ include file="_footer.jspf" %>
