package com.location.adapter.in.batch;

import com.location.application.port.in.AjouterVehiculeCommande;
import com.location.domain.model.Categorie;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Transforme une ligne CSV en commande métier. Une ligne invalide lève LigneInvalideException,
 * que le step a le droit d'ignorer (skip).
 */
@Component
public class VehiculeCsvProcessor implements ItemProcessor<VehiculeCsv, AjouterVehiculeCommande> {

    @Override
    public AjouterVehiculeCommande process(VehiculeCsv ligne) {
        return new AjouterVehiculeCommande(
                ligne.immatriculation().trim().toUpperCase(),
                ligne.marque().trim(),
                ligne.modele().trim(),
                categorie(ligne.categorie()),
                kilometrage(ligne.kilometrage()));
    }

    private Categorie categorie(String valeur) {
        String nom = valeur.trim().toUpperCase();
        return Arrays.stream(Categorie.values())
                .filter(categorie -> categorie.name().equals(nom))
                .findFirst()
                .orElseThrow(() -> new LigneInvalideException("Catégorie inconnue : " + valeur));
    }

    private int kilometrage(String valeur) {
        try {
            return Integer.parseInt(valeur.trim());
        } catch (NumberFormatException e) {
            throw new LigneInvalideException("Kilométrage invalide : " + valeur);
        }
    }
}
