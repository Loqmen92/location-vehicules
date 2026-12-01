package com.location.application;

import com.location.application.port.in.ReserverCommande;
import com.location.application.port.in.RetourCommande;
import com.location.application.port.out.ClientPersistancePort;
import com.location.application.port.out.LocationPersistancePort;
import com.location.application.port.out.NotificationPort;
import com.location.application.port.out.VehiculePersistancePort;
import com.location.application.service.LocationService;
import com.location.domain.exception.DomaineException;
import com.location.domain.model.Categorie;
import com.location.domain.model.Client;
import com.location.domain.model.Location;
import com.location.domain.model.StatutLocation;
import com.location.domain.model.StatutVehicule;
import com.location.domain.model.Vehicule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocationServiceTest {

    // Horloge figée : le test donne le même résultat aujourd'hui, demain et en CI
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-01T09:00:00Z"), ZoneId.of("Europe/Paris"));
    private final LocalDate aujourdhui = LocalDate.of(2026, 12, 1);

    @Mock VehiculePersistancePort vehicules;
    @Mock ClientPersistancePort clients;
    @Mock LocationPersistancePort locations;
    @Mock NotificationPort notifications;

    private LocationService service;
    private Vehicule clio;
    private final Client ana = new Client(1L, "Ana", "ana@mail.fr", "123456");

    @BeforeEach
    void setUp() {
        service = new LocationService(vehicules, clients, locations, notifications, clock);
        clio = new Vehicule(1L, "AB-123-CD", "Renault", "Clio", Categorie.CITADINE, 15_000, StatutVehicule.DISPONIBLE);
    }

    private Location locationReservee(Long id, LocalDate debut, LocalDate fin) {
        return new Location(id, 1L, 1L, Categorie.CITADINE, debut, fin, StatutLocation.RESERVEE,
                new BigDecimal("105"), null, null);
    }

    @Test
    void reserver_calculeLePrixEtSauvegarde() {
        when(vehicules.trouverParId(1L)).thenReturn(Optional.of(clio));
        when(clients.trouverParId(1L)).thenReturn(Optional.of(ana));
        when(locations.trouverParVehicule(1L)).thenReturn(List.of());
        when(locations.sauvegarder(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Location location = service.reserver(new ReserverCommande(1L, 1L, aujourdhui, aujourdhui.plusDays(3)));

        assertEquals(StatutLocation.RESERVEE, location.getStatutLocation());
        assertEquals(new BigDecimal("105"), location.getPrixPrevu()); // R4 : 3 jours × 35 €
    }

    @Test
    void reserver_refuseUnVehiculeDejaReserveSurLaPeriode() {
        when(vehicules.trouverParId(1L)).thenReturn(Optional.of(clio));
        when(clients.trouverParId(1L)).thenReturn(Optional.of(ana));
        when(locations.trouverParVehicule(1L))
                .thenReturn(List.of(locationReservee(10L, aujourdhui, aujourdhui.plusDays(5))));

        assertThrows(DomaineException.class, () ->
                service.reserver(new ReserverCommande(1L, 1L, aujourdhui.plusDays(2), aujourdhui.plusDays(4))));
        verify(locations, never()).sauvegarder(any());
    }

    @Test
    void retourner_calculeLaFactureMetAJourLeKilometrageEtNotifie() {
        Location location = locationReservee(10L, aujourdhui.minusDays(3), aujourdhui);
        when(locations.trouverParId(10L)).thenReturn(Optional.of(location));
        when(vehicules.trouverParId(1L)).thenReturn(Optional.of(clio));
        when(locations.sauvegarder(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // 700 km parcourus pour 600 inclus → 100 km × 0,25 € = 25 € de supplément
        Location terminee = service.retourner(new RetourCommande(10L, aujourdhui, 15_700));

        assertEquals(StatutLocation.TERMINEE, terminee.getStatutLocation());
        assertEquals(0, new BigDecimal("130").compareTo(terminee.getMontantFinal()));
        assertEquals(15_700, clio.getKilometrage());
        verify(vehicules).sauvegarder(clio);
        verify(notifications).factureEmise(terminee);
    }

    @Test
    void retourner_estIdempotent_unSecondRetourNeFactureRien() {
        Location dejaTerminee = locationReservee(10L, aujourdhui.minusDays(3), aujourdhui);
        dejaTerminee.terminer(aujourdhui, 300);
        when(locations.trouverParId(10L)).thenReturn(Optional.of(dejaTerminee));

        Location resultat = service.retourner(new RetourCommande(10L, aujourdhui, 15_300));

        assertSame(dejaTerminee, resultat);
        verify(locations, never()).sauvegarder(any());
        verify(vehicules, never()).sauvegarder(any());
        verifyNoInteractions(notifications);
    }

    @Test
    void retourner_refuseUnKilometrageQuiDiminue() {
        when(locations.trouverParId(10L))
                .thenReturn(Optional.of(locationReservee(10L, aujourdhui.minusDays(3), aujourdhui)));
        when(vehicules.trouverParId(1L)).thenReturn(Optional.of(clio));

        assertThrows(DomaineException.class, () -> service.retourner(new RetourCommande(10L, aujourdhui, 14_000)));
        verifyNoInteractions(notifications);
    }

    @Test
    void detecterRetards_marqueLesLocationsEchuesEtLesSignale() {
        Location echue = locationReservee(10L, aujourdhui.minusDays(5), aujourdhui.minusDays(1));
        when(locations.trouverReserveesAvecFinAvant(aujourdhui)).thenReturn(List.of(echue));
        when(locations.sauvegarder(any())).thenAnswer(invocation -> invocation.getArgument(0));

        int nombre = service.detecterRetards();

        assertEquals(1, nombre);
        assertEquals(StatutLocation.EN_RETARD, echue.getStatutLocation());
        verify(notifications).retardSignale(echue);
    }
}
