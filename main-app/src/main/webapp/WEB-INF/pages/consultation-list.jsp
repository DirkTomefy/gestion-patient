<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.test.view.View" %>
<%@ page import="com.test.view.ConsultationView" %>
<%@ page import="com.test.view.Ui" %>
<%@ include file="_esc.jspf" %>
<% String pageTitle = "Consultations"; %>
<%@ include file="_header.jspf" %>
<%
    List<?> consultations = (List<?>) request.getAttribute("consultations");
%>
<div class="page-head">
    <h1>Consultations</h1>
    <a <%= Ui.bouton("nouveau") %> href="<%= ctx %>/consultations/new"><%= Ui.contenu("nouveau", "Nouvelle consultation") %></a>
</div>

<%= View.liste(ctx, consultations, ConsultationView.COLONNES,
        ConsultationView.actions(), "Aucune consultation enregistrée.") %>

<%@ include file="_footer.jspf" %>
