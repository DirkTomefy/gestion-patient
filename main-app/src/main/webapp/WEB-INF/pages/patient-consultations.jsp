<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.test.model.Consultation" %>
<%@ page import="com.test.model.Patient" %>
<%@ page import="com.test.view.ConsultationView" %>
<%@ page import="com.test.view.Ui" %>
<%@ page import="com.test.view.View" %>
<%@ include file="_esc.jspf" %>
<% String pageTitle = "Consultations du patient"; %>
<%@ include file="_header.jspf" %>
<%
    Patient patient = (Patient) request.getAttribute("patient");
    @SuppressWarnings("unchecked")
    List<Consultation> consultations = (List<Consultation>) request.getAttribute("consultations");
%>
<div class="page-head">
    <h1>Consultations de <%= esc(patient.getNomComplet()) %></h1>
    <div class="d-flex gap-2">
        <% if (isMedecin) { %>
        <a <%= Ui.bouton("nouveau") %> href="<%= ctx %>/consultations/new?patientId=<%= patient.getId() %>"><%= Ui.contenu("nouveau", "Nouvelle consultation") %></a>
        <% } %>
        <a <%= Ui.bouton("retour") %> href="<%= ctx %>/patients/fiche?id=<%= patient.getId() %>"><%= Ui.contenu("retour", "Retour à la fiche") %></a>
    </div>
</div>

<p class="text-secondary"><%= consultations.size() %> consultation(s), de la plus récente à la plus ancienne.</p>

<% if (consultations.isEmpty()) { %>
<%= View.vide("Aucune consultation pour ce patient.") %>
<% } %>

<% for (Consultation c : consultations) { %>
<section class="mb-5" style="max-width:780px">
    <%= View.fiche(ctx, c, ConsultationView.detail(c), "{dateHeure} — {etablissement.nom}") %>
    <h2 class="h5 mt-3">Ordonnance</h2>
    <% if (c.getOrdonnance() == null) { %>
    <p class="text-secondary">Aucune ordonnance.
        <% if (isMedecin) { %><a href="<%= ctx %>/ordonnances/new?consultationId=<%= c.getId() %>">Créer l'ordonnance</a><% } %>
    </p>
    <% } else { %>
    <p class="text-secondary"><%= esc(ConsultationView.prescription(c.getOrdonnance())) %></p>
    <%= View.liste(ctx, c.getOrdonnance().getLignes(), ConsultationView.LIGNES, null, "Aucun médicament prescrit.") %>
    <% } %>
</section>
<% } %>

<%@ include file="_footer.jspf" %>
