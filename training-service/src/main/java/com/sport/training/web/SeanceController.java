package com.sport.training.web;

import com.sport.training.domain.Seance;
import com.sport.training.domain.TypeSeance;
import com.sport.training.service.SeanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seances")
@Tag(name = "Entrainement", description = "CRUD et suivi des seances d'entrainement")
public class SeanceController {

    private final SeanceService service;

    public SeanceController(SeanceService service) {
        this.service = service;
    }

    public record CreateSeanceRequest(String athleteId, TypeSeance type, int dureeMinutes, int intensite) {
    }

    public record UpdateSeanceRequest(TypeSeance type, int dureeMinutes, int intensite) {
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Planifier une seance (verifie le statut aupres de fitness-service)")
    public Seance planifier(@RequestBody CreateSeanceRequest req) {
        return service.planifier(req.athleteId(), req.type(), req.dureeMinutes(), req.intensite());
    }

    @GetMapping
    @Operation(summary = "Lister les seances (filtre optionnel par athleteId)")
    public List<Seance> lister(@RequestParam(required = false) String athleteId) {
        return service.lister(athleteId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une seance par son identifiant")
    public Seance obtenir(@PathVariable Long id) {
        return service.obtenir(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une seance planifiee")
    public Seance modifier(@PathVariable Long id, @RequestBody UpdateSeanceRequest req) {
        return service.modifier(id, req.type(), req.dureeMinutes(), req.intensite());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une seance")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @PatchMapping("/{id}/terminer")
    @Operation(summary = "Terminer une seance, calculer la charge (Strategy) et notifier fitness-service")
    public Seance terminer(@PathVariable Long id) {
        return service.terminer(id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> notFoundOrBad(IllegalArgumentException ex) {
        HttpStatus status = ex.getMessage().contains("introuvable") ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> conflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
    }
}
