package com.location.application.port.in;

import com.location.domain.exception.DomaineException;

import java.time.LocalDate;

/**
 * Retour d'un véhicule : kilometrage est le relevé du compteur au moment du retour.
 */
public record RetourCommande(Long locationId, LocalDate dateRetour, int kilometrage) {
    public RetourCommande {
        if (locationId == null) throw new DomaineException("Identifiant de location obligatoire");
        if (dateRetour == null) throw new DomaineException("Date de retour obligatoire");
    }
}
