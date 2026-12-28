package com.sport.training.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Aggregate Root (DDD) representant une seance d'entrainement.
 */
@Entity
public class Seance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String athleteId;

    @Enumerated(EnumType.STRING)
    private TypeSeance type;

    private int dureeMinutes;
    private int intensite; // 1 a 10

    @Enumerated(EnumType.STRING)
    private StatutSeance statut = StatutSeance.PLANIFIEE;

    private double charge;

    protected Seance() {
    }

    Seance(String athleteId, TypeSeance type, int dureeMinutes, int intensite) {
        this.athleteId = athleteId;
        this.type = type;
        this.dureeMinutes = dureeMinutes;
        this.intensite = intensite;
        this.statut = StatutSeance.PLANIFIEE;
    }

    public void modifier(TypeSeance type, int dureeMinutes, int intensite, String statutAthlete) {
        if (this.statut == StatutSeance.TERMINEE) {
            throw new IllegalStateException("Impossible de modifier une seance deja terminee");
        }
        if (type == null) throw new IllegalArgumentException("type est obligatoire");
        if (dureeMinutes <= 0 || dureeMinutes > 300) throw new IllegalArgumentException("dureeMinutes doit etre entre 1 et 300");
        if (intensite < 1 || intensite > 10) throw new IllegalArgumentException("intensite doit etre entre 1 et 10");
        if ("SURENTRAINEMENT".equalsIgnoreCase(statutAthlete) && type != TypeSeance.RECUPERATION && intensite >= 7) {
            throw new IllegalStateException("Athlete en SURENTRAINEMENT : planifiez une seance RECUPERATION ou intensite < 7");
        }
        this.type = type;
        this.dureeMinutes = dureeMinutes;
        this.intensite = intensite;
    }

    public SeanceTermineeEvent terminer() {
        if (this.statut == StatutSeance.TERMINEE) {
            throw new IllegalStateException("La seance est deja terminee");
        }
        this.charge = CalculChargeStrategy.pour(this.type).calculer(this.dureeMinutes, this.intensite);
        this.statut = StatutSeance.TERMINEE;
        return new SeanceTermineeEvent(this.id, this.athleteId, this.type, this.charge);
    }

    public Long getId() { return id; }
    public String getAthleteId() { return athleteId; }
    public TypeSeance getType() { return type; }
    public int getDureeMinutes() { return dureeMinutes; }
    public int getIntensite() { return intensite; }
    public StatutSeance getStatut() { return statut; }
    public double getCharge() { return charge; }
}
