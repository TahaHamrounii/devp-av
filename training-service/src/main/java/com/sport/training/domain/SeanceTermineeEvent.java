package com.sport.training.domain;

/**
 * Domain Event emis lorsqu'une seance est terminee.
 */
public record SeanceTermineeEvent(Long seanceId, String athleteId, TypeSeance type, double charge) {
}
