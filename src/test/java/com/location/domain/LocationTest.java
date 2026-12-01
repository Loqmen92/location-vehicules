package com.location.domain;

import com.location.domain.exception.DomaineException;
import com.location.domain.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class LocationTest {
    private final LocalDate aujourdhui = LocalDate.of(2026, 12, 1);
    private final Vehicule clio = new Vehicule(1L, "AB-123-CD", "Renault", "Clio",
            Categorie.CITADINE, 10_000, StatutVehicule.DISPONIBLE);
    private final Client ana = new Client(1L, "Ana", "ana@mail.fr", "123456");
    @Test
    void reserver_refuseUneDateDansLePasse() {
        assertThrows(DomaineException.class, () -> Location.reserver(clio, ana,
                aujourdhui.minusDays(1), aujourdhui.plusDays(2), aujourdhui));
    }
    @Test
    void chevauche_periodesQuiSeCroisent() {
        var l = Location.reserver(clio, ana, aujourdhui, aujourdhui.plusDays(5), aujourdhui);
        assertTrue(l.chevauche(aujourdhui.plusDays(3), aujourdhui.plusDays(8)));
    }
    @Test
    void chevauche_periodesQuiSeTouchent_nonPasDeChevauchement() {
        var l = Location.reserver(clio, ana, aujourdhui, aujourdhui.plusDays(5), aujourdhui);
        assertFalse(l.chevauche(aujourdhui.plusDays(5), aujourdhui.plusDays(8)));
    }
    @Test
    void terminer_deuxFois_refuse() {
        var l = Location.reserver(clio, ana, aujourdhui, aujourdhui.plusDays(2), aujourdhui);
        l.terminer(aujourdhui.plusDays(2), 300);
        assertThrows(DomaineException.class, () -> l.terminer(aujourdhui.plusDays(2), 300));
    }
}
