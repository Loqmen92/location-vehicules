package com.location.adapter.in.kafka;

import com.location.application.port.in.RetourCommande;

import java.time.LocalDate;

/**
 * Format du message publié dans "retours-vehicules" (contrat d'échange, distinct de la commande métier).
 * Exemple : {"locationId": 1, "dateRetour": "2026-12-04", "kilometrage": 15700}
 */
public record RetourVehiculeMessage(Long locationId, LocalDate dateRetour, int kilometrage) {

    public RetourCommande versCommande() {
        return new RetourCommande(locationId, dateRetour, kilometrage);
    }
}
