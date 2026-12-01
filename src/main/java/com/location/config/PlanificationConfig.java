package com.location.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Active les tâches @Scheduled (voir adapter/in/batch/BatchPlanificateur).
 */
@Configuration
@EnableScheduling
public class PlanificationConfig {
}
