<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.test.view.Erreurs" %>
<%@ page import="com.test.view.MedicamentView" %>
<%@ page import="com.test.view.Ui" %>
<%@ page import="com.test.view.View" %>
<%@ include file="_esc.jspf" %>
<% String pageTitle = "Médicament"; %>
<%@ include file="_header.jspf" %>
<%
    Object medicament = request.getAttribute("medicament");
    long prescriptions = (Long) request.getAttribute("prescriptions");
    Erreurs erreurs = (Erreurs) request.getAttribute("erreurs");
%>
<div class="page-head">
    <h1>Médicament</h1>
    <a <%= Ui.bouton("retour") %> href="<%= ctx %>/medicaments"><%= Ui.contenu("retour", "Retour à la liste") %></a>
</div>

<%= View.alerte(erreurs) %>
<%= View.fiche(ctx, medicament, MedicamentView.FICHE, "{libelle}", MedicamentView.actions(isMedecin, false)) %>

<p class="text-secondary mt-3">Prescrit dans <%= prescriptions %> ligne(s) d'ordonnance.</p>

<%@ include file="_footer.jspf" %>
