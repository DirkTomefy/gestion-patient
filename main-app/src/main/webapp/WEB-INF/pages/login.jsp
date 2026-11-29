<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.test.view.Ui" %>
<%@ page import="com.test.view.Icones" %>
<%@ include file="_esc.jspf" %>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
    String login = (String) request.getAttribute("login");
%>
<!DOCTYPE html>
<html lang="fr" data-bs-theme="light">
<head>
    <title>Se connecter | Dossiers patients</title>
    <%@ include file="_head.jspf" %>
</head>
<body class="connexion">
<section class="connexion-marque">
    <p class="marque"><%= Icones.RAVINALA %><span>Dossiers <br>patients</span></p>
    <p class="connexion-texte">Les dossiers patients sont réservés aux médecins.
        Connectez-vous avec votre identifiant.</p>
</section>
<main class="connexion-panneau">
    <button class="btn btn-icone btn-barre connexion-theme" type="button" data-dfw-theme
            aria-label="Changer de thème" title="Changer de thème">
        <i class="bi bi-moon-stars theme-sombre" aria-hidden="true"></i>
        <i class="bi bi-sun theme-clair" aria-hidden="true"></i>
    </button>
    <form action="<%= ctx %>/login" method="post" class="connexion-form">
        <h1 class="h2 mb-4">Se connecter</h1>
        <% if (error != null) { %>
            <div class="alert alert-danger" role="alert"><%= esc(error) %></div>
        <% } %>
        <div class="mb-3">
            <label class="form-label" for="f_login">Identifiant</label>
            <input class="form-control form-control-lg" type="text" id="f_login" name="login"
                   value="<%= esc(login) %>" required autofocus autocomplete="username">
        </div>
        <div class="mb-4">
            <label class="form-label" for="f_mdp">Mot de passe</label>
            <input class="form-control form-control-lg" type="password" id="f_mdp" name="motDePasse"
                   required autocomplete="current-password">
        </div>
        <button type="submit" <%= Ui.bouton("connexion", "btn-lg w-100") %>><%= Ui.contenu("connexion", "Se connecter") %></button>
    </form>
</main>
<script src="<%= ctx %>/assets/vendor/bootstrap/bootstrap.bundle.min.js"></script>
<script src="<%= ctx %>/assets/app.js"></script>
</body>
</html>
