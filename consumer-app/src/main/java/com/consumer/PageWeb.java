package com.consumer;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

public final class PageWeb {
    private final int port;
    private final Journal journal;

    public PageWeb(int port, Journal journal) {
        this.port = port;
        this.journal = journal;
    }

    public void demarrer() throws IOException {
        HttpServer serveur = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
        serveur.createContext("/", this::repondre);
        serveur.start();
        System.out.println("Page : http://localhost:" + port + "/");
    }

    private void repondre(HttpExchange echange) throws IOException {
        try (echange) {
            byte[] corps = html(journal.recents()).getBytes(StandardCharsets.UTF_8);
            echange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            echange.sendResponseHeaders(200, corps.length);
            echange.getResponseBody().write(corps);
        }
    }

    private static String html(List<Evenement> evenements) {
        StringBuilder lignes = new StringBuilder();
        for (Evenement e : evenements) {
            lignes.append("<tr>");
            for (Object valeur : new Object[] {e.getDate(), e.getAction(), e.getPatientId(), e.getNom(), e.getPrenom()}) {
                lignes.append("<td>").append(echapper(valeur)).append("</td>");
            }
            lignes.append("</tr>\n");
        }
        return """
                <!DOCTYPE html>
                <html lang="fr">
                <head>
                <meta charset="UTF-8">
                <meta http-equiv="refresh" content="3">
                <title>Événements patients</title>
                </head>
                <body>
                <h1>Événements patients</h1>
                <p>Messages affichés : %d</p>
                <table border="1" cellpadding="6">
                <tr><th>Date</th><th>Action</th><th>Id</th><th>Nom</th><th>Prénom</th></tr>
                %s</table>
                </body>
                </html>
                """.formatted(evenements.size(), lignes);
    }

    private static String echapper(Object valeur) {
        if (valeur == null) return "";
        return valeur.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
