package com.location.adapter.out.kafka;

import com.location.domain.model.Location;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FactureEmiseEvent(String type, Long locationId, Long vehiculeId, Long clientId,
                                LocalDate dateDebut, LocalDate dateFinPrevue, LocalDate dateRetour,
                                BigDecimal prixPrevu, BigDecimal montantFinal) {

    public static FactureEmiseEvent depuis(Location location) {
        return new FactureEmiseEvent("FACTURE_EMISE", location.getId(), location.getVehiculeId(),
                location.getClientId(), location.getDateDebut(), location.getDateFin(), location.getDateRetour(),
                location.getPrixPrevu(), location.getMontantFinal());
    }
}
