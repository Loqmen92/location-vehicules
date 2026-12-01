package com.location;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Les règles de l'architecture hexagonale, vérifiées à chaque build :
 * une dépendance interdite fait échouer les tests au lieu d'être découverte en revue de code.
 */
@AnalyzeClasses(packages = "com.location", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule le_domaine_est_du_java_pur = noClasses()
            .that().resideInAPackage("com.location.domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta..", "tools.jackson..", "com.fasterxml.jackson..")
            .because("le domaine ne doit dépendre d'aucun framework");

    @ArchTest
    static final ArchRule le_domaine_ne_connait_ni_application_ni_adapters = noClasses()
            .that().resideInAPackage("com.location.domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "com.location.application..", "com.location.adapter..", "com.location.config..")
            .because("les dépendances pointent vers le domaine, jamais l'inverse");

    @ArchTest
    static final ArchRule l_application_ne_connait_pas_les_adapters = noClasses()
            .that().resideInAPackage("com.location.application..")
            .should().dependOnClassesThat().resideInAnyPackage("com.location.adapter..", "com.location.config..")
            .because("l'application ne voit le monde extérieur qu'à travers ses ports");

    @ArchTest
    static final ArchRule les_adapters_entrants_ignorent_les_adapters_sortants = noClasses()
            .that().resideInAPackage("com.location.adapter.in..")
            .should().dependOnClassesThat().resideInAPackage("com.location.adapter.out..")
            .because("un adapter entrant passe par un cas d'utilisation, pas directement par la base ou Kafka");
}
