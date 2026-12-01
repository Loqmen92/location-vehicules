package com.location.adapter.in.batch;

import com.location.domain.exception.IntrouvableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobExecutionException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Point d'entrée unique pour lancer les jobs (appelé par l'API d'administration et par la planification).
 * JobLauncher étant déprécié en Spring Batch 6, on passe par JobOperator.
 */
@Component
public class BatchLanceur {

    private static final Logger log = LoggerFactory.getLogger(BatchLanceur.class);

    private final JobOperator jobOperator;
    private final Job importVehiculesJob;
    private final Job detecterRetardsJob;
    private final Path repertoireImport;
    private final Clock clock;

    public BatchLanceur(JobOperator jobOperator,
                        @Qualifier(ImportVehiculesJobConfig.NOM_JOB) Job importVehiculesJob,
                        @Qualifier(DetecterRetardsJobConfig.NOM_JOB) Job detecterRetardsJob,
                        @Value("${location.batch.repertoire-import}") String repertoireImport,
                        Clock clock) {
        this.jobOperator = jobOperator;
        this.importVehiculesJob = importVehiculesJob;
        this.detecterRetardsJob = detecterRetardsJob;
        this.repertoireImport = Path.of(repertoireImport).toAbsolutePath().normalize();
        this.clock = clock;
    }

    public ResultatBatch lancerImport(String fichier) throws JobExecutionException {
        Path chemin = repertoireImport.resolve(fichier).normalize();
        // On refuse de lire en dehors du répertoire d'import (ex. fichier=../../etc/passwd)
        if (!chemin.startsWith(repertoireImport) || !Files.isRegularFile(chemin)) {
            throw new IntrouvableException("Fichier d'import introuvable : " + fichier);
        }
        JobParameters parametres = new JobParametersBuilder()
                .addString("fichier", chemin.toString())
                .addLocalDateTime("lancement", LocalDateTime.now(clock))
                .toJobParameters();
        return lancer(importVehiculesJob, parametres);
    }

    public ResultatBatch lancerDetectionRetards() throws JobExecutionException {
        JobParameters parametres = new JobParametersBuilder()
                .addLocalDateTime("lancement", LocalDateTime.now(clock))
                .toJobParameters();
        return lancer(detecterRetardsJob, parametres);
    }

    private ResultatBatch lancer(Job job, JobParameters parametres) throws JobExecutionException {
        JobExecution execution = jobOperator.start(job, parametres);
        ResultatBatch resultat = ResultatBatch.depuis(execution);
        log.info("Job {} terminé : {}", job.getName(), resultat);
        return resultat;
    }
}
