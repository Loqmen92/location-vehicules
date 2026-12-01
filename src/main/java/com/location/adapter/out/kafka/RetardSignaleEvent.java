package com.location.adapter.out.kafka;

import com.location.domain.model.Location;

import java.time.LocalDate;

public record RetardSignaleEvent(String type, Long locationId, Long vehiculeId, Long clientId,
                                 LocalDate dateFinPrevue) {

    public static RetardSignaleEvent depuis(Location location) {
        return new RetardSignaleEvent("RETARD_SIGNALE", location.getId(), location.getVehiculeId(),
                location.getClientId(), location.getDateFin());
    }
}
