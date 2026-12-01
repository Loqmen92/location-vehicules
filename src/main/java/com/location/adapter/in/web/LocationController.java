package com.location.adapter.in.web;

import com.location.adapter.in.web.dto.LocationResponse;
import com.location.adapter.in.web.dto.ReservationRequest;
import com.location.application.port.in.ConsultationUseCase;
import com.location.application.port.in.ReserverVehiculeUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final ReserverVehiculeUseCase reserverVehicule;
    private final ConsultationUseCase consultation;

    public LocationController(ReserverVehiculeUseCase reserverVehicule, ConsultationUseCase consultation) {
        this.reserverVehicule = reserverVehicule;
        this.consultation = consultation;
    }

    @PostMapping
    public ResponseEntity<LocationResponse> reserver(@Valid @RequestBody ReservationRequest requete) {
        LocationResponse location = LocationResponse.depuis(reserverVehicule.reserver(requete.versCommande()));
        return ResponseEntity.created(URI.create("/api/locations/" + location.id())).body(location);
    }

    @GetMapping("/{id}")
    public LocationResponse trouver(@PathVariable Long id) {
        return LocationResponse.depuis(consultation.trouverLocation(id));
    }
}
