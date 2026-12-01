package com.location.adapter.in.web.dto;

import com.location.domain.model.Categorie;
import com.location.domain.model.StatutVehicule;
import com.location.domain.model.Vehicule;

import java.math.BigDecimal;

public record VehiculeResponse(Long id, String immatriculation, String marque, String modele, Categorie categorie,
                               BigDecimal tarifJournalier, int kilometrage, StatutVehicule statut) {

    public static VehiculeResponse depuis(Vehicule vehicule) {
        return new VehiculeResponse(vehicule.getId(), vehicule.getImmatriculation(), vehicule.getMarque(),
                vehicule.getModele(), vehicule.getCategorie(), vehicule.getCategorie().tarifJournalier(),
                vehicule.getKilometrage(), vehicule.getStatutVehicule());
    }
}
