package com.location.adapter.in.batch;

import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.step.StepExecution;

/**
 * Résumé lisible d'une exécution de job (pour la réponse HTTP et les logs).
 */
public record ResultatBatch(Long executionId, String job, String statut, long lues, long ecrites,
                            long ignorees, String detail) {

    public static ResultatBatch depuis(JobExecution execution) {
        long lues = 0, ecrites = 0, ignorees = 0;
        for (StepExecution step : execution.getStepExecutions()) {
            lues += step.getReadCount();
            ecrites += step.getWriteCount();
            ignorees += step.getSkipCount();
        }
        return new ResultatBatch(execution.getId(), execution.getJobInstance().getJobName(),
                execution.getStatus().name(), lues, ecrites, ignorees,
                execution.getExitStatus().getExitDescription());
    }
}
