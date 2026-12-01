package com.location.domain.service;

import com.location.domain.model.Categorie;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class Tarification {

    //R4 Prix prévu = nombre de jours × tarif journalier de la catégorie
    //R5 Au retour : 200 km inclus par jour prévu ; au-delà, 0,25 € par km
    //R6 Retour en retard : pénalité de 1,5 × tarif journalier par jour de retard

    public static final int KM_INCLUS_PAR_JOUR = 200;
    public static final BigDecimal PRIX_KM_SUPPLEMENTAIRE = new BigDecimal("0.25");
    public static final BigDecimal COEFFICIENT_RETARD =  new BigDecimal("1.5");

    private Tarification() {}

    public static long nombreDeJours(LocalDate debut, LocalDate fin) {
        return Math.max(1, ChronoUnit.DAYS.between(debut, fin));
    }

    public static BigDecimal prixBase(Categorie categorie, long jours) {
        return categorie.tarifJournalier().multiply(BigDecimal.valueOf(jours));
    }

    public static BigDecimal supplementKilometrique(long joursPrevus, int kmParcourus) {
        long kmEnTrop = Math.max(0, kmParcourus - KM_INCLUS_PAR_JOUR * joursPrevus);
        return PRIX_KM_SUPPLEMENTAIRE.multiply(BigDecimal.valueOf(kmEnTrop));
    }

    public static BigDecimal penaliteRetard(Categorie categorie, long joursDeRetard) {
        return categorie.tarifJournalier().multiply(COEFFICIENT_RETARD)
                .multiply(BigDecimal.valueOf(Math.max(0, joursDeRetard)));
    }

    public static BigDecimal facture(Categorie categorie, LocalDate debut, LocalDate finPrevue, LocalDate dateRetour, int kmParcourus) {
        long joursPrevus = nombreDeJours(debut, finPrevue);
        long joursDeRetard = ChronoUnit.DAYS.between(finPrevue, dateRetour);
        return prixBase(categorie, joursPrevus)
                .add(supplementKilometrique(joursPrevus, kmParcourus))
                .add(penaliteRetard(categorie, joursDeRetard));
    }
}
