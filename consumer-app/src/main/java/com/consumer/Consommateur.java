package com.consumer;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

import com.consumer.config.Env;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.Delivery;

public final class Consommateur {
    private static final int ATTENTE_MS = 3000;

    private final ObjectMapper json = new ObjectMapper();
    private final ConnectionFactory factory = new ConnectionFactory();
    private final String file;
    private final Journal journal;

    public Consommateur(Env env, Journal journal) {
        this.journal = journal;
        this.file = env.get("RABBITMQ_QUEUE", "patient.evenements");
        factory.setHost(env.get("RABBITMQ_HOST", "127.0.0.1"));
        factory.setPort(env.get("RABBITMQ_PORT", 5672, Integer::parseInt));
        factory.setUsername(env.require("RABBITMQ_USER"));
        factory.setPassword(env.require("RABBITMQ_PASSWORD"));
        factory.setNetworkRecoveryInterval(ATTENTE_MS);
    }

    public void demarrer() throws IOException, InterruptedException {
        Channel canal = connecter().createChannel();
        canal.queueDeclare(file, true, false, false, null);
        canal.basicConsume(file, false, (tag, message) -> traiter(canal, message), tag -> { });
        System.out.println("En écoute de la file " + file);
    }

    private Connection connecter() throws InterruptedException {
        while (true) {
            try {
                return factory.newConnection("consumer-app");
            } catch (IOException | TimeoutException e) {
                System.err.println("RabbitMQ injoignable, nouvel essai : " + e);
                Thread.sleep(ATTENTE_MS);
            }
        }
    }

    private void traiter(Channel canal, Delivery message) throws IOException {
        long tag = message.getEnvelope().getDeliveryTag();
        try {
            Evenement evenement = json.readValue(message.getBody(), Evenement.class);
            journal.ajouter(evenement);
            System.out.println("Reçu : " + evenement);
        } catch (IOException e) {
            System.err.println("Message illisible ignoré : " + e.getMessage());
            canal.basicReject(tag, false);
            return;
        }
        canal.basicAck(tag, false);
    }
}
