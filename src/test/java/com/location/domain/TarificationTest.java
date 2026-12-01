package com.location.domain;

import com.location.domain.model.Categorie;
import com.location.domain.service.Tarification;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TarificationTest {
    @Test
    void prixBase_troisJoursEnCitadine() {
        assertEquals(new BigDecimal("105"), Tarification.prixBase(Categorie.CITADINE, 3));
    }
    @Test
    void supplement_auDelaDe200KmParJour() {
        // 3 jours = 600 km inclus ; 700 km parcourus → 100 km × 0,25 €
        assertEquals(0, new BigDecimal("25").compareTo(
                Tarification.supplementKilometrique(3, 700)));
    }
    @Test
    void penalite_deuxJoursEnBerline() {
        // 55 × 1,5 × 2 = 165
        assertEquals(0, new BigDecimal("165").compareTo(
                Tarification.penaliteRetard(Categorie.BERLINE, 2)));
    }
}
