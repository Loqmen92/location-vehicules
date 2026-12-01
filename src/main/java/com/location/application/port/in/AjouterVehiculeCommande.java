package com.location.application.port.in;

import com.location.domain.model.Categorie;

public record AjouterVehiculeCommande(String immatriculation, String marque, String modele,
                                      Categorie categorie, int kilometrage) {
}
