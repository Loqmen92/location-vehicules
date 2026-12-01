package com.location.application.port.in;

import com.location.domain.model.Vehicule;

public interface AjouterVehiculeUseCase {
    Vehicule ajouter(AjouterVehiculeCommande commande);
}
