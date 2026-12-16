<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.test.form.ConsultationSaisie" %>
<%@ page import="com.test.form.MesureSaisie" %>
<%@ page import="com.test.model.Parametre" %>
<%@ page import="com.test.view.ConsultationView" %>
<%@ page import="com.test.view.Champ" %>
<%@ page import="com.test.view.Erreurs" %>
<%@ page import="com.test.view.Ui" %>
<%@ page import="com.test.view.View" %>
<%@ include file="_esc.jspf" %>
<%
    ConsultationSaisie saisie = (ConsultationSaisie) request.getAttribute("saisie");
    @SuppressWarnings("unchecked")
    List<Champ> champs = (List<Champ>) request.getAttribute("champs");
    @SuppressWarnings("unchecked")
    List<Parametre> parametres = (List<Parametre>) request.getAttribute("parametres");
    @SuppressWarnings("unchecked")
    List<MesureSaisie> mesures = (List<MesureSaisie>) request.getAttribute("mesures");
    Erreurs erreurs = (Erreurs) request.getAttribute("erreurs");
    String pageTitle = "Nouvelle consultation";
%>
<%@ include file="_header.jspf" %>
<div class="page-head">
    <h1>Nouvelle consultation</h1>
</div>

<%= View.alerte(erreurs) %>
<form class="card dfw-saisie" method="post" action="<%= ctx %>/consultations/save">
    <div class="card-body">
        <%= View.champs(saisie, "consultation", champs, erreurs) %>
        <%= ConsultationView.mesures(parametres, mesures, erreurs) %>
    </div>
    <div class="card-footer dfw-saisie-boutons">
        <button type="submit" <%= Ui.bouton("enregistrer") %>><%= Ui.contenu("enregistrer", "Enregistrer et passer à l'ordonnance") %></button>
        <a <%= Ui.bouton("annuler") %> href="<%= ctx %>/consultations"><%= Ui.contenu("annuler", "Annuler") %></a>
    </div>
</form>

<%@ include file="_footer.jspf" %>
