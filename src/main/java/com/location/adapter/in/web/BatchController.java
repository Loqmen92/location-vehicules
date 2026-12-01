package com.location.adapter.in.web;

import com.location.adapter.in.batch.BatchLanceur;
import com.location.adapter.in.batch.ResultatBatch;
import org.springframework.batch.core.job.JobExecutionException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Déclenchement manuel des jobs (exploitation, démo). Synchrone : la réponse arrive à la fin du job.
 */
@RestController
@RequestMapping("/api/admin/batch")
public class BatchController {

    private final BatchLanceur lanceur;

    public BatchController(BatchLanceur lanceur) {
        this.lanceur = lanceur;
    }

    /** @param fichier nom du fichier, relatif au répertoire d'import (location.batch.repertoire-import) */
    @PostMapping("/import-vehicules")
    public ResultatBatch importerVehicules(@RequestParam(defaultValue = "vehicules.csv") String fichier)
            throws JobExecutionException {
        return lanceur.lancerImport(fichier);
    }

    @PostMapping("/retards")
    public ResultatBatch detecterRetards() throws JobExecutionException {
        return lanceur.lancerDetectionRetards();
    }
}
