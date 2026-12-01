package com.location.config;

import com.location.domain.exception.DomaineException;
import com.location.domain.exception.IntrouvableException;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.ConsumerRecordRecoverer;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    private static final Logger log = LoggerFactory.getLogger(KafkaConfig.class);
    private static final int PARTITIONS = 3;

    @Bean
    public NewTopic topicRetoursVehicules(@Value("${location.kafka.topics.retours}") String nom) {
        return TopicBuilder.name(nom).partitions(PARTITIONS).replicas(1).build();
    }

    /** Même nombre de partitions que le topic d'origine : le message en échec garde sa partition. */
    @Bean
    public NewTopic topicRetoursVehiculesDlt(@Value("${location.kafka.topics.retours}") String nom) {
        return TopicBuilder.name(nom + "-dlt").partitions(PARTITIONS).replicas(1).build();
    }

    @Bean
    public NewTopic topicFactures(@Value("${location.kafka.topics.factures}") String nom) {
        return TopicBuilder.name(nom).partitions(PARTITIONS).replicas(1).build();
    }

    /**
     * Stratégie d'erreur du consumer, détectée automatiquement par Spring Boot :
     * - erreur technique : 2 nouvelles tentatives espacées d'1 seconde, puis DLT ;
     * - erreur métier (DomaineException, IntrouvableException) ou message illisible : DLT directement,
     *   car réessayer donnerait le même résultat.
     */
    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> kafkaTemplate,
                                                 ProducerFactory<Object, Object> producerFactory) {
        // Un message illisible arrive sous forme d'octets bruts : on le republie tel quel, sans le
        // ré-encoder en JSON. Les autres messages passent par le KafkaTemplate JSON de Spring Boot.
        KafkaTemplate<Object, Object> templateOctets = new KafkaTemplate<>(producerFactory
                .copyWithConfigurationOverride(Map.of(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                        ByteArraySerializer.class)));
        Map<Class<?>, KafkaOperations<?, ?>> templates = new LinkedHashMap<>();
        templates.put(byte[].class, templateOctets);
        templates.put(Object.class, kafkaTemplate);

        // Destination par défaut : <topic>-dlt, même partition
        DeadLetterPublishingRecoverer versDlt = new DeadLetterPublishingRecoverer(templates);
        ConsumerRecordRecoverer tracerPuisDlt = (message, erreur) -> {
            log.warn("Message {}-{}@{} envoyé dans le DLT : {}", message.topic(), message.partition(),
                    message.offset(), NestedExceptionUtils.getMostSpecificCause(erreur).getMessage());
            versDlt.accept(message, erreur);
        };
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(tracerPuisDlt, new FixedBackOff(1000L, 2L));
        errorHandler.addNotRetryableExceptions(DomaineException.class, IntrouvableException.class);
        return errorHandler;
    }
}
