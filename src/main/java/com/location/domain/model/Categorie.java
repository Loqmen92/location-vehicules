package com.location.domain.model;

import java.math.BigDecimal;

public enum Categorie {
    CITADINE(new BigDecimal("35")),
    BERLINE(new BigDecimal("55")),
    UTILITAIRE(new BigDecimal("70"));

    private final BigDecimal tarifJournalier;
    Categorie(BigDecimal tarifJournalier) {this.tarifJournalier = tarifJournalier;}
    public BigDecimal tarifJournalier() {return tarifJournalier;}
}
