<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.test.view.View" %>
<%@ page import="com.test.view.PatientView" %>
<%@ include file="_esc.jspf" %>
<% String pageTitle = "Recherche"; %>
<%@ include file="_header.jspf" %>
<%
    List<?> patients = (List<?>) request.getAttribute("patients");
%>
<div class="page-head">
    <h1>Recherche de patients</h1>
</div>

<%= View.recherche(ctx, "/patients/search", PatientView.CRITERES, request.getParameterMap()) %>

<%= View.liste(ctx, patients, PatientView.COLONNES,
        PatientView.actions(isMedecin, true), "Aucun patient ne correspond aux critères.") %>

<%@ include file="_footer.jspf" %>
