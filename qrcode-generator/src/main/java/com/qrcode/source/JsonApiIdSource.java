package com.qrcode.source;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonApiIdSource implements IdSource {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final URI url;
    private final String idField;
    private final String apiKey;
    private final HttpClient client;
    private final Duration timeout;

    public JsonApiIdSource(URI url, String apiKey, String idField, Duration timeout) {
        this.url = url;
        this.apiKey = apiKey;
        this.idField = idField;
        this.timeout = timeout;
        this.client = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    @Override
    public List<String> fetchIds() throws Exception {
        JsonNode root = MAPPER.readTree(get());
        if (!root.isArray()) {
            throw new IllegalStateException("La réponse de " + url + " n'est pas un tableau JSON");
        }
        List<String> ids = new ArrayList<>();
        for (JsonNode item : root) {
            JsonNode id = item.get(idField);
            if (id == null || id.isNull() || id.asText().isBlank()) {
                System.err.println("[ignoré] élément sans champ '" + idField + "' : " + item);
            } else {
                ids.add(id.asText());
            }
        }
        return ids;
    }

    private String get() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(url)
                .timeout(timeout)
                .header("Accept", "application/json")
                .header("X-Api-Key", apiKey)
                .GET()
                .build();
        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (java.io.IOException e) {
            throw new IllegalStateException("API injoignable (" + url + ") : "
                    + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()), e);
        }
        if (response.statusCode() / 100 != 2) {
            throw new IllegalStateException("GET " + url + " -> HTTP " + response.statusCode());
        }
        return response.body();
    }
}
