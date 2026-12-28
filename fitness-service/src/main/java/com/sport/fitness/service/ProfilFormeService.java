package com.sport.fitness.service;

import com.sport.fitness.domain.ProfilForme;
import com.sport.fitness.messaging.ProfilStatutKafkaProducer;
import com.sport.fitness.repository.ProfilFormeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfilFormeService {

    private final ProfilFormeRepository repository;
    private final ProfilStatutKafkaProducer kafkaProducer;

    public ProfilFormeService(ProfilFormeRepository repository, ProfilStatutKafkaProducer kafkaProducer) {
        this.repository = repository;
        this.kafkaProducer = kafkaProducer;
    }

    public ProfilForme creer(String athleteId, String nom, double poidsKg, double tailleCm, int fatigue) {
        ProfilForme saved = repository.save(new ProfilForme(athleteId, nom, poidsKg, tailleCm, fatigue));
        kafkaProducer.publierStatut(saved.getAthleteId(), saved.getStatut().name());
        return saved;
    }

    public List<ProfilForme> lister() {
        return repository.findAll();
    }

    public ProfilForme obtenir(String athleteId) {
        return repository.findById(athleteId)
                .orElseThrow(() -> new IllegalArgumentException("Profil introuvable : " + athleteId));
    }

    public ProfilForme modifier(String athleteId, String nom, double poidsKg, double tailleCm, int fatigue) {
        ProfilForme profil = obtenir(athleteId);
        profil.mettreAJour(nom, poidsKg, tailleCm, fatigue);
        ProfilForme saved = repository.save(profil);
        kafkaProducer.publierStatut(saved.getAthleteId(), saved.getStatut().name());
        return saved;
    }

    public void supprimer(String athleteId) {
        ProfilForme profil = obtenir(athleteId);
        repository.delete(profil);
        kafkaProducer.publierStatut(athleteId, "APTE");
    }

    public ProfilForme ajusterFatigue(String athleteId, int delta) {
        ProfilForme profil = obtenir(athleteId);
        profil.ajusterFatigue(delta);
        ProfilForme saved = repository.save(profil);
        kafkaProducer.publierStatut(saved.getAthleteId(), saved.getStatut().name());
        return saved;
    }

    public ProfilForme reposer(String athleteId) {
        ProfilForme profil = obtenir(athleteId);
        profil.reposer();
        ProfilForme saved = repository.save(profil);
        kafkaProducer.publierStatut(saved.getAthleteId(), saved.getStatut().name());
        return saved;
    }
}
