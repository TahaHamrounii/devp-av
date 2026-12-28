package com.sport.fitness.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sport.fitness.service.ProfilFormeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consommateur Kafka asynchrone ecoutant le topic seances-terminees
 * pour mettre a jour automatiquement la fatigue de l'athlete.
 */
@Component
public class SeanceKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(SeanceKafkaConsumer.class);

    private final ProfilFormeService service;
    private final ObjectMapper objectMapper;

    public SeanceKafkaConsumer(ProfilFormeService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${app.kafka.topic:seances-terminees}", groupId = "${spring.kafka.consumer.group-id:fitness-group}")
    public void onSeanceTerminee(String message) {
        try {
            JsonNode json = objectMapper.readTree(message);
            String athleteId = json.get("athleteId").asText();
            String type = json.get("type").asText();
            double charge = json.get("charge").asDouble();

            int delta = "RECUPERATION".equalsIgnoreCase(type) ? -2 : (charge >= 400 ? 2 : 1);
            service.ajusterFatigue(athleteId, delta);
            log.info("Kafka <- recu SeanceTermineeEvent athlete='{}' type={} charge={} -> delta fatigue={}",
                    athleteId, type, charge, delta);
        } catch (Exception ex) {
            log.warn("Impossible de traiter l'evenement Kafka '{}': {}", message, ex.getMessage());
        }
    }
}
