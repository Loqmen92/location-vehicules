package com.location.adapter.in.web.dto;

import com.location.application.port.in.AjouterVehiculeCommande;
import com.location.domain.model.Categorie;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

public record AjouterVehiculeRequest(
        @NotBlank @Pattern(regexp = "^[A-Z]{2}-\\d{3}-[A-Z]{2}$", message = "format attendu : AB-123-CD")
        String immatriculation,
        @NotBlank String marque,
        @NotBlank String modele,
        @NotNull Categorie categorie,
        @PositiveOrZero int kilometrage) {

    public AjouterVehiculeCommande versCommande() {
        return new AjouterVehiculeCommande(immatriculation, marque, modele, categorie, kilometrage);
    }
}
