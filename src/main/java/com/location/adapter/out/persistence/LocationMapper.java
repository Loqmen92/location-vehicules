package com.location.adapter.out.persistence;

import com.location.domain.model.Location;

final class LocationMapper {

    private LocationMapper() {}

    static Location versDomaine(LocationEntity entity) {
        return new Location(entity.getId(), entity.getVehiculeId(), entity.getClientId(), entity.getCategorie(),
                entity.getDateDebut(), entity.getDateFin(), entity.getStatut(), entity.getPrixPrevu(),
                entity.getDateRetour(), entity.getMontantFinal());
    }

    static LocationEntity versEntite(Location location) {
        return new LocationEntity(location.getId(), location.getVehiculeId(), location.getClientId(),
                location.getCategorie(), location.getDateDebut(), location.getDateFin(), location.getPrixPrevu(),
                location.getStatutLocation(), location.getDateRetour(), location.getMontantFinal());
    }
}
