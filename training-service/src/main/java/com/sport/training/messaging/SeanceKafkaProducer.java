package com.sport.training.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sport.training.domain.SeanceTermineeEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Producteur Kafka asynchrone publiant SeanceTermineeEvent sur le topic seances-terminees.
 */
@Component
public class SeanceKafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(SeanceKafkaProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final boolean enabled;
    private final String topic;

    public SeanceKafkaProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${app.kafka.enabled:false}") boolean enabled,
            @Value("${app.kafka.topic:seances-terminees}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.topic = topic;
    }

    public void publier(SeanceTermineeEvent event) {
        if (!enabled) {
            log.info("[Kafka desactive localement] SeanceTermineeEvent : {}", event);
            return;
        }
        try {
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, event.athleteId(), json);
            log.info("Kafka -> topic='{}' key='{}' payload={}", topic, event.athleteId(), json);
        } catch (Exception ex) {
            log.error("Erreur envoi Kafka pour seance {}: {}", event.seanceId(), ex.getMessage());
        }
    }
}
