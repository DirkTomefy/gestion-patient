package com.qrcode.messaging;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.TimeoutException;

import com.qrcode.QrCodeGenerator;
import com.qrcode.config.Env;
import com.qrcode.storage.ImageStorage;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.Delivery;

public class PatientListener {
    private static final int ATTENTE_MS = 3000;

    private final ConnectionFactory factory = new ConnectionFactory();
    private final String fileCreation;
    private final String fileSuppression;
    private final QrCodeGenerator generator;
    private final ImageStorage storage;

    public PatientListener(Env env, QrCodeGenerator generator, ImageStorage storage) {
        this.generator = generator;
        this.storage = storage;
        this.fileCreation = env.get("RABBITMQ_QUEUE_CREATION", "patient.creation");
        this.fileSuppression = env.get("RABBITMQ_QUEUE_SUPPRESSION", "patient.suppression");
        factory.setHost(env.get("RABBITMQ_HOST", "127.0.0.1"));
        factory.setPort(env.get("RABBITMQ_PORT", 5672, Integer::parseInt));
        factory.setUsername(env.require("RABBITMQ_USER"));
        factory.setPassword(env.require("RABBITMQ_PASSWORD"));
        factory.setNetworkRecoveryInterval(ATTENTE_MS);
    }

    public void start() throws IOException, InterruptedException {
        Channel canal = connecter().createChannel();
        canal.basicQos(1);
        canal.queueDeclare(fileCreation, true, false, false, null);
        canal.queueDeclare(fileSuppression, true, false, false, null);
        canal.basicConsume(fileCreation, false, (tag, message) -> traiter(canal, message, true), tag -> { });
        canal.basicConsume(fileSuppression, false, (tag, message) -> traiter(canal, message, false), tag -> { });
        System.out.println("En écoute de " + fileCreation + " et " + fileSuppression);
    }

    private Connection connecter() throws InterruptedException {
        while (true) {
            try {
                return factory.newConnection("qrcode-generator");
            } catch (IOException | TimeoutException e) {
                System.err.println("RabbitMQ injoignable, nouvel essai : " + e);
                Thread.sleep(ATTENTE_MS);
            }
        }
    }

    private void traiter(Channel canal, Delivery message, boolean creation) throws IOException {
        long tag = message.getEnvelope().getDeliveryTag();
        String id = new String(message.getBody(), StandardCharsets.UTF_8).strip();
        if (!id.matches("[0-9]{1,19}")) {
            System.err.println("[ignoré] id invalide : '" + id + "'");
            canal.basicReject(tag, false);
            return;
        }
        try {
            if (creation) {
                Path path = generator.generate(id);
                System.out.println("[créé]     " + id + " -> " + path);
            } else {
                System.out.println((storage.delete(id) ? "[supprimé] " : "[absent]   ") + id);
            }
            canal.basicAck(tag, false);
        } catch (Exception e) {
            System.err.println("[erreur]   " + id + " : " + e.getMessage());
            canal.basicReject(tag, false);
        }
    }
}
