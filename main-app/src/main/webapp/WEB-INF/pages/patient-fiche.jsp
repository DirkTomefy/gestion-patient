<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.test.view.View" %>
<%@ page import="com.test.view.PatientView" %>
<%@ page import="com.test.view.Ui" %>
<%@ include file="_esc.jspf" %>
<% String pageTitle = "Fiche patient"; %>
<%@ include file="_header.jspf" %>
<%
    Object patient = request.getAttribute("patient");
%>
<div class="page-head">
    <h1>Fiche patient</h1>
    <a <%= Ui.bouton("retour") %> href="<%= ctx %>/patients"><%= Ui.contenu("retour", "Retour à la liste") %></a>
</div>

<%= View.fiche(ctx, patient, PatientView.FICHE, "{nom} {prenom}",
        PatientView.actions(isMedecin, false)) %>

<% String qrcodeUrl = (String) request.getAttribute("qrcodeUrl"); %>
<% if (qrcodeUrl != null) { %>
<section class="card dfw-fiche mt-4">
    <div class="card-header"><h2 class="h5 mb-0">QR code</h2></div>
    <div class="card-body text-center">
        <img src="<%= esc(qrcodeUrl) %>" alt="QR code du patient" width="200" height="200"
             onerror="this.hidden = true; this.nextElementSibling.hidden = false;">
        <p class="text-secondary mb-0" hidden>QR code pas encore généré.</p>
    </div>
</section>
<% } %>

<%@ include file="_footer.jspf" %>
