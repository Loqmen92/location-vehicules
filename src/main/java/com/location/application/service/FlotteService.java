package com.location.application.service;

import com.location.application.port.in.AjouterVehiculeCommande;
import com.location.application.port.in.AjouterVehiculeUseCase;
import com.location.application.port.out.VehiculePersistancePort;
import com.location.domain.exception.DomaineException;
import com.location.domain.model.Vehicule;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestion de la flotte. Utilisé à la fois par l'API REST et par le batch d'import.
 */
@Service
@Transactional
public class FlotteService implements AjouterVehiculeUseCase {

    private final VehiculePersistancePort vehicules;

    public FlotteService(VehiculePersistancePort vehicules) {
        this.vehicules = vehicules;
    }

    @Override
    public Vehicule ajouter(AjouterVehiculeCommande commande) {
        if (vehicules.existeParImmatriculation(commande.immatriculation())) {
            throw new DomaineException("Immatriculation " + commande.immatriculation() + " déjà présente dans la flotte");
        }
        return vehicules.sauvegarder(Vehicule.nouveau(commande.immatriculation(), commande.marque(),
                commande.modele(), commande.categorie(), commande.kilometrage()));
    }
}
