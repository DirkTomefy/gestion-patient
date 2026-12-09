package com.test.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.MessageProperties;
import com.test.config.Proprietes;

import jakarta.annotation.PreDestroy;

@Service
public class PatientEventPublisher {
    private static final Logger LOG = LoggerFactory.getLogger(PatientEventPublisher.class);
    private static final int DELAI_MS = 2000;

    private final String fileCreation = Proprietes.get("rabbitmq.queue.creation");
    private final String fileSuppression = Proprietes.get("rabbitmq.queue.suppression");
    private Connection connexion;
    private Channel canal;

    public void creation(Long patientId) {
        publier(fileCreation, patientId);
    }

    public void suppression(Long patientId) {
        publier(fileSuppression, patientId);
    }

    private synchronized void publier(String file, Long patientId) {
        try {
            ouvrir();
            canal.basicPublish("", file, MessageProperties.PERSISTENT_TEXT_PLAIN,
                    String.valueOf(patientId).getBytes(StandardCharsets.UTF_8));
            canal.waitForConfirmsOrDie(DELAI_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.error("Envoi RabbitMQ interrompu : {} {}", file, patientId);
        } catch (Exception e) {
            LOG.error("Envoi RabbitMQ impossible : {} {}", file, patientId, e);
            fermer();
        }
    }

    private void ouvrir() throws IOException, TimeoutException {
        if (canal != null && canal.isOpen()) return;
        fermer();

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(Proprietes.get("rabbitmq.host"));
        factory.setPort(Integer.parseInt(Proprietes.get("rabbitmq.port")));
        factory.setUsername(Proprietes.get("rabbitmq.user"));
        factory.setPassword(Proprietes.get("rabbitmq.password"));
        factory.setConnectionTimeout(DELAI_MS);
        factory.setAutomaticRecoveryEnabled(false);

        connexion = factory.newConnection("main-app");
        canal = connexion.createChannel();
        canal.queueDeclare(fileCreation, true, false, false, null);
        canal.queueDeclare(fileSuppression, true, false, false, null);
        canal.confirmSelect();
    }

    @PreDestroy
    public synchronized void fermer() {
        if (connexion != null) connexion.abort(DELAI_MS);
        connexion = null;
        canal = null;
    }
}
