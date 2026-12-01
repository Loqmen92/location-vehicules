package com.location.adapter.in.batch;

import com.location.application.port.in.AjouterVehiculeCommande;
import com.location.domain.exception.DomaineException;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Job "chunk" : lire le CSV par paquets de 10 lignes, transformer, écrire, valider la transaction.
 */
@Configuration
public class ImportVehiculesJobConfig {

    public static final String NOM_JOB = "importVehiculesJob";
    private static final int TAILLE_CHUNK = 10;
    private static final int LIMITE_LIGNES_IGNOREES = 10;

    /** @StepScope : le bean est créé au démarrage du step, quand le paramètre "fichier" est connu. */
    @Bean
    @StepScope
    public FlatFileItemReader<VehiculeCsv> lecteurVehiculesCsv(@Value("#{jobParameters['fichier']}") String fichier) {
        return new FlatFileItemReaderBuilder<VehiculeCsv>()
                .name("lecteurVehiculesCsv")
                .resource(new FileSystemResource(fichier))
                .encoding("UTF-8")
                .linesToSkip(1)
                .delimited()
                .delimiter(",")
                .names("immatriculation", "marque", "modele", "categorie", "kilometrage")
                .targetType(VehiculeCsv.class)
                .build();
    }

    @Bean
    public Step importVehiculesStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                                    FlatFileItemReader<VehiculeCsv> lecteurVehiculesCsv,
                                    VehiculeCsvProcessor processor, AjouterVehiculeWriter writer,
                                    LignesIgnoreesListener lignesIgnorees) {
        return new StepBuilder("importVehiculesStep", jobRepository)
                .<VehiculeCsv, AjouterVehiculeCommande>chunk(TAILLE_CHUNK)
                .transactionManager(transactionManager)
                .reader(lecteurVehiculesCsv)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skip(LigneInvalideException.class, FlatFileParseException.class,
                        DomaineException.class, DataIntegrityViolationException.class)
                .skipLimit(LIMITE_LIGNES_IGNOREES)
                .skipListener(lignesIgnorees)
                .build();
    }

    @Bean
    public Job importVehiculesJob(JobRepository jobRepository, Step importVehiculesStep) {
        return new JobBuilder(NOM_JOB, jobRepository)
                .start(importVehiculesStep)
                .build();
    }
}
