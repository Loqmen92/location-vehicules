package com.location.adapter.in.web.dto;

import com.location.domain.model.Categorie;
import com.location.domain.model.Location;
import com.location.domain.model.StatutLocation;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LocationResponse(Long id, Long vehiculeId, Long clientId, Categorie categorie,
                               LocalDate dateDebut, LocalDate dateFin, BigDecimal prixPrevu, StatutLocation statut,
                               LocalDate dateRetour, BigDecimal montantFinal) {

    public static LocationResponse depuis(Location location) {
        return new LocationResponse(location.getId(), location.getVehiculeId(), location.getClientId(),
                location.getCategorie(), location.getDateDebut(), location.getDateFin(), location.getPrixPrevu(),
                location.getStatutLocation(), location.getDateRetour(), location.getMontantFinal());
    }
}
