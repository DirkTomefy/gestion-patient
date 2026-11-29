<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.test.model.Patient" %>
<%@ page import="com.test.view.Erreurs" %>
<%@ page import="com.test.view.PatientView" %>
<%@ page import="com.test.view.View" %>
<%@ include file="_esc.jspf" %>
<%
    Patient p = (Patient) request.getAttribute("patient");
    if (p == null) p = new Patient();
    Erreurs erreurs = (Erreurs) request.getAttribute("erreurs");
    boolean edit = p.getId() != null;
    String pageTitle = edit ? "Modifier patient" : "Nouveau patient";
%>
<%@ include file="_header.jspf" %>
<div class="page-head">
    <h1><%= edit ? "Modifier le patient" : "Nouveau patient" %></h1>
</div>

<%= View.formulaire(ctx, "/patients/save", p, "patient", PatientView.SAISIE, erreurs,
        edit ? "Enregistrer" : "Créer", edit ? "/patients/fiche?id=" + p.getId() : "/patients") %>

<%@ include file="_footer.jspf" %>
