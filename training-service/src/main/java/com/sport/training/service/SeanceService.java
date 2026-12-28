package com.sport.training.service;

import com.sport.training.domain.Seance;
import com.sport.training.domain.SeanceFactory;
import com.sport.training.domain.SeanceTermineeEvent;
import com.sport.training.domain.TypeSeance;
import com.sport.training.messaging.ProfilStatutKafkaConsumer;
import com.sport.training.messaging.SeanceKafkaProducer;
import com.sport.training.repository.SeanceRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SeanceService {

    private final SeanceRepository repository;
    private final ProfilStatutKafkaConsumer profilStatutCache;
    private final ApplicationEventPublisher eventPublisher;
    private final SeanceKafkaProducer kafkaProducer;

    public SeanceService(
            SeanceRepository repository,
            ProfilStatutKafkaConsumer profilStatutCache,
            ApplicationEventPublisher eventPublisher,
            SeanceKafkaProducer kafkaProducer
    ) {
        this.repository = repository;
        this.profilStatutCache = profilStatutCache;
        this.eventPublisher = eventPublisher;
        this.kafkaProducer = kafkaProducer;
    }

    public Seance planifier(String athleteId, TypeSeance type, int dureeMinutes, int intensite) {
        String statutAthlete = profilStatutCache.getStatutAthlete(athleteId);
        Seance seance = SeanceFactory.creer(athleteId, type, dureeMinutes, intensite, statutAthlete);
        return repository.save(seance);
    }

    public List<Seance> lister(String athleteId) {
        return (athleteId != null && !athleteId.isBlank())
                ? repository.findByAthleteId(athleteId)
                : repository.findAll();
    }

    public Seance obtenir(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Seance introuvable : " + id));
    }

    public Seance modifier(Long id, TypeSeance type, int dureeMinutes, int intensite) {
        Seance seance = obtenir(id);
        String statutAthlete = profilStatutCache.getStatutAthlete(seance.getAthleteId());
        seance.modifier(type, dureeMinutes, intensite, statutAthlete);
        return repository.save(seance);
    }

    public void supprimer(Long id) {
        Seance seance = obtenir(id);
        repository.delete(seance);
    }

    public Seance terminer(Long id) {
        Seance seance = obtenir(id);
        SeanceTermineeEvent event = seance.terminer();
        Seance saved = repository.save(seance);
        eventPublisher.publishEvent(event);
        return saved;
    }

    /**
     * Pattern Observer : publie l'evenement SeanceTermineeEvent de maniere asynchrone sur Kafka.
     */
    @EventListener
    public void onSeanceTerminee(SeanceTermineeEvent event) {
        kafkaProducer.publier(event);
    }
}
