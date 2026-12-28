package com.sport.fitness.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Producteur Kafka publiant les changements de statut d'un athlete sur le topic profils-forme-events.
 */
@Component
public class ProfilStatutKafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(ProfilStatutKafkaProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final boolean enabled;
    private final String topic;

    public ProfilStatutKafkaProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${app.kafka.enabled:false}") boolean enabled,
            @Value("${app.kafka.profils-topic:profils-forme-events}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.topic = topic;
    }

    public void publierStatut(String athleteId, String statut) {
        if (!enabled) {
            log.info("[Kafka desactive localement] ProfilStatutEvent athlete='{}' statut={}", athleteId, statut);
            return;
        }
        try {
            String json = objectMapper.writeValueAsString(Map.of("athleteId", athleteId, "statut", statut));
            kafkaTemplate.send(topic, athleteId, json);
            log.info("Kafka -> topic='{}' key='{}' payload={}", topic, athleteId, json);
        } catch (Exception ex) {
            log.error("Erreur envoi Kafka statut athlete {}: {}", athleteId, ex.getMessage());
        }
    }
}
