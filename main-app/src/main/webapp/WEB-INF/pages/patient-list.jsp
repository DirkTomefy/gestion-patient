<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.test.view.View" %>
<%@ page import="com.test.view.PatientView" %>
<%@ page import="com.test.view.Ui" %>
<%@ include file="_esc.jspf" %>
<% String pageTitle = "Patients"; %>
<%@ include file="_header.jspf" %>
<%
    List<?> patients = (List<?>) request.getAttribute("patients");
%>
<div class="page-head">
    <h1>Liste des patients</h1>
    <% if (isMedecin) { %>
        <a <%= Ui.bouton("nouveau") %> href="<%= ctx %>/patients/new"><%= Ui.contenu("nouveau", "Nouveau patient") %></a>
    <% } %>
</div>

<%= View.liste(ctx, patients, PatientView.COLONNES,
        PatientView.actions(isMedecin, true), "Aucun patient enregistré.") %>

<%@ include file="_footer.jspf" %>
