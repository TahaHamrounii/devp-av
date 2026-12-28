package com.sport.training.domain;

/**
 * Pattern Factory : cree une Seance en validant les invariants metier et le surentrainement.
 */
public class SeanceFactory {

    public static Seance creer(String athleteId, TypeSeance type, int dureeMinutes, int intensite, String statutAthlete) {
        if (athleteId == null || athleteId.isBlank()) {
            throw new IllegalArgumentException("athleteId est obligatoire");
        }
        if (type == null) {
            throw new IllegalArgumentException("type est obligatoire");
        }
        if (dureeMinutes <= 0 || dureeMinutes > 300) {
            throw new IllegalArgumentException("dureeMinutes doit etre entre 1 et 300");
        }
        if (intensite < 1 || intensite > 10) {
            throw new IllegalArgumentException("intensite doit etre entre 1 et 10");
        }
        if ("SURENTRAINEMENT".equalsIgnoreCase(statutAthlete) && type != TypeSeance.RECUPERATION && intensite >= 7) {
            throw new IllegalStateException("Athlete en SURENTRAINEMENT : planifiez une seance RECUPERATION ou intensite < 7");
        }
        return new Seance(athleteId.trim(), type, dureeMinutes, intensite);
    }
}
