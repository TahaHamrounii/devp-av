package com.sport.fitness.web;

import com.sport.fitness.domain.ProfilForme;
import com.sport.fitness.service.ProfilFormeService;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/profils")
@Tag(name = "Mise en Forme", description = "CRUD profil physique, IMC, fatigue et statut d'aptitude")
public class ProfilFormeController {

    private final ProfilFormeService service;

    public ProfilFormeController(ProfilFormeService service) {
        this.service = service;
    }

    public record CreateProfilRequest(String athleteId, String nom, double poidsKg, double tailleCm, int fatigue) {
    }

    public record UpdateProfilRequest(String nom, double poidsKg, double tailleCm, int fatigue) {
    }

    public record FatigueRequest(int delta) {
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Creer un profil de mise en forme")
    public ProfilForme creer(@RequestBody CreateProfilRequest req) {
        return service.creer(req.athleteId(), req.nom(), req.poidsKg(), req.tailleCm(), req.fatigue());
    }

    @GetMapping
    @Operation(summary = "Lister tous les profils")
    public List<ProfilForme> lister() {
        return service.lister();
    }

    @GetMapping("/{athleteId}")
    @Operation(summary = "Consulter un profil et son statut (appele aussi par training-service)")
    public ProfilForme obtenir(@PathVariable String athleteId) {
        return service.obtenir(athleteId);
    }

    @PutMapping("/{athleteId}")
    @Operation(summary = "Modifier un profil de mise en forme")
    public ProfilForme modifier(@PathVariable String athleteId, @RequestBody UpdateProfilRequest req) {
        return service.modifier(athleteId, req.nom(), req.poidsKg(), req.tailleCm(), req.fatigue());
    }

    @DeleteMapping("/{athleteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un profil de mise en forme")
    public void supprimer(@PathVariable String athleteId) {
        service.supprimer(athleteId);
    }

    @PatchMapping("/{athleteId}/fatigue")
    @Operation(summary = "Ajuster la fatigue d'un athlete (appele aussi par training-service en fin de seance)")
    public ProfilForme ajusterFatigue(@PathVariable String athleteId, @RequestBody FatigueRequest req) {
        return service.ajusterFatigue(athleteId, req.delta());
    }

    @PatchMapping("/{athleteId}/repos")
    @Operation(summary = "Enregistrer une periode de repos (-3 fatigue)")
    public ProfilForme reposer(@PathVariable String athleteId) {
        return service.reposer(athleteId);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> notFoundOrBad(IllegalArgumentException ex) {
        HttpStatus status = ex.getMessage().contains("introuvable") ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(Map.of("error", ex.getMessage()));
    }
}
