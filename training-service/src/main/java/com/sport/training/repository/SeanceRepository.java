package com.sport.training.repository;

import com.sport.training.domain.Seance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeanceRepository extends JpaRepository<Seance, Long> {
    List<Seance> findByAthleteId(String athleteId);
}
