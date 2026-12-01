package com.location.adapter.in.batch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Déclenchement nocturne des jobs. Les horaires sont dans application.yaml.
 */
@Component
public class BatchPlanificateur {

    private static final Logger log = LoggerFactory.getLogger(BatchPlanificateur.class);

    private final BatchLanceur lanceur;
    private final String fichierImport;

    public BatchPlanificateur(BatchLanceur lanceur, @Value("${location.batch.fichier-import}") String fichierImport) {
        this.lanceur = lanceur;
        this.fichierImport = fichierImport;
    }

    @Scheduled(cron = "${location.batch.import.cron}", zone = "Europe/Paris")
    public void importNocturne() {
        try {
            lanceur.lancerImport(fichierImport);
        } catch (Exception e) {
            log.error("Échec de l'import planifié des véhicules", e);
        }
    }

    @Scheduled(cron = "${location.batch.retards.cron}", zone = "Europe/Paris")
    public void detectionNocturneDesRetards() {
        try {
            lanceur.lancerDetectionRetards();
        } catch (Exception e) {
            log.error("Échec de la détection planifiée des retards", e);
        }
    }
}
