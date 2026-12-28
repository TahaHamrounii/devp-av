package com.sport.training.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Consommateur Kafka maintenant un cache local (Event-Carried State Transfer)
 * du statut de forme de chaque athlete recu depuis fitness-service.
 */
@Component
public class ProfilStatutKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(ProfilStatutKafkaConsumer.class);

    private final Map<String, String> statutsParAthlete = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    public ProfilStatutKafkaConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${app.kafka.profils-topic:profils-forme-events}", groupId = "${spring.kafka.consumer.group-id:training-group}")
    public void onProfilStatut(String message) {
        try {
            JsonNode json = objectMapper.readTree(message);
            String athleteId = json.get("athleteId").asText();
            String statut = json.get("statut").asText();
            statutsParAthlete.put(athleteId, statut);
            log.info("Kafka <- recu ProfilStatutEvent athlete='{}' statut={}", athleteId, statut);
        } catch (Exception ex) {
            log.warn("Impossible de traiter l'evenement Kafka '{}': {}", message, ex.getMessage());
        }
    }

    public String getStatutAthlete(String athleteId) {
        return statutsParAthlete.getOrDefault(athleteId, "APTE");
    }
}
