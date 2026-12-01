package com.location.adapter.in.batch;

import com.location.application.port.in.AjouterVehiculeCommande;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.stereotype.Component;

/**
 * Trace chaque ligne ignorée : un skip silencieux serait une perte de données invisible.
 */
@Component
public class LignesIgnoreesListener implements SkipListener<VehiculeCsv, AjouterVehiculeCommande> {

    private static final Logger log = LoggerFactory.getLogger(LignesIgnoreesListener.class);

    @Override
    public void onSkipInRead(Throwable erreur) {
        log.warn("Ligne illisible ignorée : {}", erreur.getMessage());
    }

    @Override
    public void onSkipInProcess(VehiculeCsv ligne, Throwable erreur) {
        log.warn("Ligne {} ignorée : {}", ligne, erreur.getMessage());
    }

    @Override
    public void onSkipInWrite(AjouterVehiculeCommande commande, Throwable erreur) {
        log.warn("Véhicule {} non importé : {}", commande.immatriculation(), erreur.getMessage());
    }
}
