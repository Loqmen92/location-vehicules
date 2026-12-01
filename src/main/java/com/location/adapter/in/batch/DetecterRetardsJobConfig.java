package com.location.adapter.in.batch;

import com.location.application.port.in.DetecterRetardsUseCase;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Job "tasklet" : une seule action, déléguée au cas d'utilisation DetecterRetardsUseCase (R7).
 */
@Configuration
public class DetecterRetardsJobConfig {

    public static final String NOM_JOB = "detecterRetardsJob";

    @Bean
    public Tasklet detecterRetardsTasklet(DetecterRetardsUseCase detecterRetards) {
        return (contribution, chunkContext) -> {
            int nombre = detecterRetards.detecterRetards();
            contribution.incrementWriteCount(nombre);
            return RepeatStatus.FINISHED;
        };
    }

    @Bean
    public Step detecterRetardsStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                                    Tasklet detecterRetardsTasklet) {
        return new StepBuilder("detecterRetardsStep", jobRepository)
                .tasklet(detecterRetardsTasklet, transactionManager)
                .build();
    }

    @Bean
    public Job detecterRetardsJob(JobRepository jobRepository, Step detecterRetardsStep) {
        return new JobBuilder(NOM_JOB, jobRepository)
                .start(detecterRetardsStep)
                .build();
    }
}
