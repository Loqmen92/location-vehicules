package com.location.application.port.in;

import com.location.domain.model.Location;

public interface ReserverVehiculeUseCase {
    Location reserver(ReserverCommande commande);
}
