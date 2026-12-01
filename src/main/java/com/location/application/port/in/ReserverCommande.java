package com.location.application.port.in;

import com.location.domain.exception.DomaineException;

import java.time.LocalDate;

/**
 * Demande de réservation, indépendante du canal d'entrée (REST, Kafka, batch...).
 */
public record ReserverCommande(Long vehiculeId, Long clientId, LocalDate dateDebut, LocalDate dateFin) {
    public ReserverCommande {
        if (vehiculeId == null || clientId == null) throw new DomaineException("Véhicule et client obligatoires");
        if (dateDebut == null || dateFin == null) throw new DomaineException("Dates de début et de fin obligatoires");
    }
}
