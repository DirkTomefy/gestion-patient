<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.test.model.Consultation" %>
<%@ page import="com.test.view.View" %>
<%@ page import="com.test.view.ConsultationView" %>
<%@ page import="com.test.view.Ui" %>
<%@ include file="_esc.jspf" %>
<% String pageTitle = "Consultation"; %>
<%@ include file="_header.jspf" %>
<%
    Consultation consultation = (Consultation) request.getAttribute("consultation");
    List<?> lignes = consultation.getOrdonnance() == null ? List.of() : consultation.getOrdonnance().getLignes();
%>
<div class="page-head">
    <h1>Consultation</h1>
    <a <%= Ui.bouton("retour") %> href="<%= ctx %>/consultations"><%= Ui.contenu("retour", "Retour à la liste") %></a>
</div>

<%= View.fiche(ctx, consultation, ConsultationView.fiche(consultation), "{patient.nomComplet} — {dateHeure}") %>

<h2 class="h4 mt-4">Ordonnance</h2>
<% if (consultation.getOrdonnance() == null) { %>
<p class="text-secondary">Aucune ordonnance pour cette consultation.</p>
<% if (isMedecin) { %>
<a <%= Ui.bouton("nouveau") %> href="<%= ctx %>/ordonnances/new?consultationId=<%= consultation.getId() %>"><%= Ui.contenu("nouveau", "Créer l'ordonnance") %></a>
<% } %>
<% } else { %>
<p class="text-secondary"><%= esc(ConsultationView.prescription(consultation.getOrdonnance())) %></p>
<%= View.liste(ctx, lignes, ConsultationView.LIGNES, null, "Aucun médicament prescrit.") %>
<% } %>

<%@ include file="_footer.jspf" %>
