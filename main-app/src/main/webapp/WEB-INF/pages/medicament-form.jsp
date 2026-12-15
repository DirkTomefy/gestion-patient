<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.test.form.MedicamentSaisie" %>
<%@ page import="com.test.view.Erreurs" %>
<%@ page import="com.test.view.MedicamentView" %>
<%@ page import="com.test.view.View" %>
<%@ include file="_esc.jspf" %>
<%
    MedicamentSaisie m = (MedicamentSaisie) request.getAttribute("medicament");
    if (m == null) m = new MedicamentSaisie();
    Erreurs erreurs = (Erreurs) request.getAttribute("erreurs");
    boolean edit = m.getId() != null;
    String pageTitle = edit ? "Modifier médicament" : "Nouveau médicament";
%>
<%@ include file="_header.jspf" %>
<div class="page-head">
    <h1><%= edit ? "Modifier le médicament" : "Nouveau médicament" %></h1>
</div>

<%= View.formulaire(ctx, "/medicaments/save", m, "medicament", MedicamentView.SAISIE, erreurs,
        edit ? "Enregistrer" : "Créer", edit ? "/medicaments/fiche?id=" + m.getId() : "/medicaments") %>

<%@ include file="_footer.jspf" %>
