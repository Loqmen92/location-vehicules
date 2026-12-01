package com.location.adapter.in.web;

import com.location.adapter.in.web.dto.AjouterVehiculeRequest;
import com.location.adapter.in.web.dto.VehiculeResponse;
import com.location.application.port.in.AjouterVehiculeUseCase;
import com.location.application.port.in.ConsultationUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/vehicules")
public class VehiculeController {

    private final ConsultationUseCase consultation;
    private final AjouterVehiculeUseCase ajouterVehicule;

    public VehiculeController(ConsultationUseCase consultation, AjouterVehiculeUseCase ajouterVehicule) {
        this.consultation = consultation;
        this.ajouterVehicule = ajouterVehicule;
    }

    @GetMapping
    public List<VehiculeResponse> lister() {
        return consultation.listerVehicules().stream().map(VehiculeResponse::depuis).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeResponse ajouter(@Valid @RequestBody AjouterVehiculeRequest requete) {
        return VehiculeResponse.depuis(ajouterVehicule.ajouter(requete.versCommande()));
    }
}
