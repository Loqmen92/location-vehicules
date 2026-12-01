package com.location.application.service;

import com.location.application.port.in.ConsultationUseCase;
import com.location.application.port.in.DetecterRetardsUseCase;
import com.location.application.port.in.ReserverCommande;
import com.location.application.port.in.ReserverVehiculeUseCase;
import com.location.application.port.in.RetourCommande;
import com.location.application.port.in.RetournerVehiculeUseCase;
import com.location.application.port.out.ClientPersistancePort;
import com.location.application.port.out.LocationPersistancePort;
import com.location.application.port.out.NotificationPort;
import com.location.application.port.out.VehiculePersistancePort;
import com.location.domain.exception.DomaineException;
import com.location.domain.exception.IntrouvableException;
import com.location.domain.model.Client;
import com.location.domain.model.Location;
import com.location.domain.model.Vehicule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Orchestre les cas d'utilisation autour d'une location : charge les objets du domaine
 * via les ports de sortie, applique les règles du domaine, sauvegarde et notifie.
 * Compromis assumé : @Service / @Transactional ici, jamais dans le domaine.
 */
@Service
@Transactional
public class LocationService implements ReserverVehiculeUseCase, RetournerVehiculeUseCase,
        DetecterRetardsUseCase, ConsultationUseCase {

    private static final Logger log = LoggerFactory.getLogger(LocationService.class);

    private final VehiculePersistancePort vehicules;
    private final ClientPersistancePort clients;
    private final LocationPersistancePort locations;
    private final NotificationPort notifications;
    private final Clock clock;

    public LocationService(VehiculePersistancePort vehicules, ClientPersistancePort clients,
                           LocationPersistancePort locations, NotificationPort notifications, Clock clock) {
        this.vehicules = vehicules;
        this.clients = clients;
        this.locations = locations;
        this.notifications = notifications;
        this.clock = clock;
    }

    // R2, R3, R4
    @Override
    public Location reserver(ReserverCommande commande) {
        Vehicule vehicule = vehicules.trouverParId(commande.vehiculeId())
                .orElseThrow(() -> new IntrouvableException("Véhicule " + commande.vehiculeId() + " introuvable"));
        Client client = clients.trouverParId(commande.clientId())
                .orElseThrow(() -> new IntrouvableException("Client " + commande.clientId() + " introuvable"));

        Location location = Location.reserver(vehicule, client, commande.dateDebut(), commande.dateFin(),
                LocalDate.now(clock));

        boolean dejaReserve = locations.trouverParVehicule(vehicule.getId()).stream()
                .filter(Location::isActive)
                .anyMatch(existante -> existante.chevauche(commande.dateDebut(), commande.dateFin()));
        if (dejaReserve) {
            throw new DomaineException("Le véhicule " + vehicule.getImmatriculation()
                    + " est déjà réservé sur cette période");
        }
        return locations.sauvegarder(location);
    }

    // R5, R6, R8 — idempotent : un même retour reçu deux fois ne facture qu'une fois
    @Override
    public Location retourner(RetourCommande commande) {
        Location location = locations.trouverParId(commande.locationId())
                .orElseThrow(() -> new IntrouvableException("Location " + commande.locationId() + " introuvable"));
        if (location.isTerminee()) {
            log.info("Location {} déjà terminée : retour ignoré", location.getId());
            return location;
        }
        Vehicule vehicule = vehicules.trouverParId(location.getVehiculeId())
                .orElseThrow(() -> new IntrouvableException("Véhicule " + location.getVehiculeId() + " introuvable"));

        int kmParcourus = commande.kilometrage() - vehicule.getKilometrage();
        vehicule.kilometrageUpdate(commande.kilometrage());
        location.terminer(commande.dateRetour(), kmParcourus);

        vehicules.sauvegarder(vehicule);
        Location terminee = locations.sauvegarder(location);
        notifications.factureEmise(terminee);
        return terminee;
    }

    // R7
    @Override
    public int detecterRetards() {
        LocalDate aujourdhui = LocalDate.now(clock);
        int nombre = 0;
        for (Location location : locations.trouverReserveesAvecFinAvant(aujourdhui)) {
            if (location.marquerEnRetard(aujourdhui)) {
                notifications.retardSignale(locations.sauvegarder(location));
                nombre++;
            }
        }
        log.info("{} location(s) passée(s) en retard", nombre);
        return nombre;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> listerVehicules() {
        return vehicules.trouverTous();
    }

    @Override
    @Transactional(readOnly = true)
    public Location trouverLocation(Long id) {
        return locations.trouverParId(id)
                .orElseThrow(() -> new IntrouvableException("Location " + id + " introuvable"));
    }
}
