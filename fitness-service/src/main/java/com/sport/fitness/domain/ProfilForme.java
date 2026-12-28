package com.sport.fitness.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

/**
 * Aggregate Root (DDD) representant le profil de mise en forme d'un athlete.
 */
@Entity
public class ProfilForme {

    @Id
    private String athleteId;

    private String nom;
    private double poidsKg;
    private double tailleCm;
    private int fatigue; // 1 a 10

    @Enumerated(EnumType.STRING)
    private StatutForme statut;

    protected ProfilForme() {
    }

    public ProfilForme(String athleteId, String nom, double poidsKg, double tailleCm, int fatigue) {
        if (athleteId == null || athleteId.isBlank()) throw new IllegalArgumentException("athleteId est obligatoire");
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("nom est obligatoire");
        if (poidsKg <= 20 || tailleCm < 100) throw new IllegalArgumentException("poids ou taille invalide");
        this.athleteId = athleteId.trim();
        this.nom = nom.trim();
        this.poidsKg = poidsKg;
        this.tailleCm = tailleCm;
        this.fatigue = clamp(fatigue);
        evaluerStatut();
    }

    public void mettreAJour(String nom, double poidsKg, double tailleCm, int fatigue) {
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("nom est obligatoire");
        if (poidsKg <= 20 || tailleCm < 100) throw new IllegalArgumentException("poids ou taille invalide");
        this.nom = nom.trim();
        this.poidsKg = poidsKg;
        this.tailleCm = tailleCm;
        this.fatigue = clamp(fatigue);
        evaluerStatut();
    }

    public void ajusterFatigue(int delta) {
        this.fatigue = clamp(this.fatigue + delta);
        evaluerStatut();
    }

    public void reposer() {
        ajusterFatigue(-3);
    }

    public double getImc() {
        double m = tailleCm / 100.0;
        return Math.round((poidsKg / (m * m)) * 10.0) / 10.0;
    }

    private void evaluerStatut() {
        if (fatigue >= 9) {
            this.statut = StatutForme.SURENTRAINEMENT;
        } else if (fatigue >= 7) {
            this.statut = StatutForme.REPOS_RECOMMANDE;
        } else {
            this.statut = StatutForme.APTE;
        }
    }

    private int clamp(int val) {
        return Math.max(1, Math.min(10, val));
    }

    public String getAthleteId() { return athleteId; }
    public String getNom() { return nom; }
    public double getPoidsKg() { return poidsKg; }
    public double getTailleCm() { return tailleCm; }
    public int getFatigue() { return fatigue; }
    public StatutForme getStatut() { return statut; }
}
