package com.location.adapter.in.batch;

import com.location.application.port.in.AjouterVehiculeCommande;
import com.location.application.port.in.AjouterVehiculeUseCase;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.stereotype.Component;

/**
 * Le batch ne parle pas à la base directement : il passe par le même cas d'utilisation
 * que l'API REST, donc par les mêmes règles (immatriculation unique...).
 */
@Component
public class AjouterVehiculeWriter implements ItemWriter<AjouterVehiculeCommande> {

    private final AjouterVehiculeUseCase ajouterVehicule;

    public AjouterVehiculeWriter(AjouterVehiculeUseCase ajouterVehicule) {
        this.ajouterVehicule = ajouterVehicule;
    }

    @Override
    public void write(Chunk<? extends AjouterVehiculeCommande> commandes) {
        for (AjouterVehiculeCommande commande : commandes) {
            ajouterVehicule.ajouter(commande);
        }
    }
}
