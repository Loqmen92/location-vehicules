package com.location.adapter.in.web.dto;

import com.location.application.port.in.ReserverCommande;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ReservationRequest(@NotNull Long vehiculeId, @NotNull Long clientId,
                                 @NotNull LocalDate dateDebut, @NotNull LocalDate dateFin) {

    public ReserverCommande versCommande() {
        return new ReserverCommande(vehiculeId, clientId, dateDebut, dateFin);
    }
}
