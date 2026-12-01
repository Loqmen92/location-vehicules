package com.location.adapter.out.kafka;

import com.location.application.port.out.NotificationPort;
import com.location.domain.model.Location;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Implémente le port de notification en publiant des événements JSON dans le topic "factures".
 */
@Component
public class KafkaNotificationAdapter implements NotificationPort {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public KafkaNotificationAdapter(KafkaTemplate<String, Object> kafkaTemplate,
                                    @Value("${location.kafka.topics.factures}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void factureEmise(Location location) {
        publier(location, FactureEmiseEvent.depuis(location));
    }

    @Override
    public void retardSignale(Location location) {
        publier(location, RetardSignaleEvent.depuis(location));
    }

    /**
     * Clé = identifiant de la location : tous les événements d'une même location vont dans la même
     * partition et restent donc dans l'ordre. L'envoi est attendu (join) : si Kafka refuse le message,
     * l'exception annule la transaction en cours. Limite connue : Kafka peut avoir reçu l'événement
     * alors que la transaction base échoue ensuite (voir pattern Outbox dans le README).
     */
    private void publier(Location location, Object evenement) {
        kafkaTemplate.send(topic, String.valueOf(location.getId()), evenement).join();
    }
}
