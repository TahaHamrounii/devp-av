package com.sport.training.domain;

/**
 * Pattern Strategy : calcule la charge d'entrainement selon le type de seance.
 */
@FunctionalInterface
public interface CalculChargeStrategy {
    double calculer(int dureeMinutes, int intensite);

    static CalculChargeStrategy pour(TypeSeance type) {
        return switch (type) {
            case CARDIO -> (d, i) -> Math.round(d * i * 1.2 * 10.0) / 10.0;
            case MUSCULATION -> (d, i) -> Math.round(d * i * 1.0 * 10.0) / 10.0;
            case RECUPERATION -> (d, i) -> Math.round(d * i * 0.5 * 10.0) / 10.0;
        };
    }
}
