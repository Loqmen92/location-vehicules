package com.location.application.port.in;

import com.location.domain.model.Location;

public interface RetournerVehiculeUseCase {
    Location retourner(RetourCommande commande);
}
