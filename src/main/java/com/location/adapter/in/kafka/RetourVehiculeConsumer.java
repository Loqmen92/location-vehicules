package com.location.adapter.in.kafka;

import com.location.application.port.in.RetournerVehiculeUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/**
 * Reçoit les retours de véhicules envoyés par les agences. Aucune règle métier ici :
 * on traduit le message en commande et on appelle le cas d'utilisation.
 * En cas d'exception, c'est le DefaultErrorHandler (config/KafkaConfig) qui décide : réessai ou DLT.
 */
@Component
public class RetourVehiculeConsumer {

    private static final Logger log = LoggerFactory.getLogger(RetourVehiculeConsumer.class);

    private final RetournerVehiculeUseCase retournerVehicule;

    public RetourVehiculeConsumer(RetournerVehiculeUseCase retournerVehicule) {
        this.retournerVehicule = retournerVehicule;
    }

    @KafkaListener(topics = "${location.kafka.topics.retours}")
    public void consommer(RetourVehiculeMessage message,
                          @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                          @Header(KafkaHeaders.OFFSET) long offset) {
        log.info("Retour reçu (partition {}, offset {}) : {}", partition, offset, message);
        retournerVehicule.retourner(message.versCommande());
    }
}
