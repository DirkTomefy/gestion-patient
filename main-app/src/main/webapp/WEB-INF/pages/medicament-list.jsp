<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.test.view.MedicamentView" %>
<%@ page import="com.test.view.Ui" %>
<%@ page import="com.test.view.View" %>
<%@ include file="_esc.jspf" %>
<% String pageTitle = "Médicaments"; %>
<%@ include file="_header.jspf" %>
<%
    List<?> medicaments = (List<?>) request.getAttribute("medicaments");
%>
<div class="page-head">
    <h1>Liste des médicaments</h1>
    <% if (isMedecin) { %>
        <a <%= Ui.bouton("nouveau") %> href="<%= ctx %>/medicaments/new"><%= Ui.contenu("nouveau", "Nouveau médicament") %></a>
    <% } %>
</div>

<%= View.liste(ctx, medicaments, MedicamentView.COLONNES,
        MedicamentView.actions(isMedecin, true), "Aucun médicament enregistré.") %>

<%@ include file="_footer.jspf" %>
