package com.location.application.port.out;

import com.location.domain.model.Location;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LocationPersistancePort {
    Optional<Location> trouverParId(Long id);
    List<Location> trouverParVehicule(Long vehiculeId);
    /** Locations au statut RESERVEE dont la date de fin est strictement antérieure à la date donnée. */
    List<Location> trouverReserveesAvecFinAvant(LocalDate date);
    Location sauvegarder(Location location);
}
