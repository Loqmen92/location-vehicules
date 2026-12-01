package com.location.application.port.out;

import com.location.domain.model.Vehicule;

import java.util.List;
import java.util.Optional;

public interface VehiculePersistancePort {
    Optional<Vehicule> trouverParId(Long id);
    boolean existeParImmatriculation(String immatriculation);
    List<Vehicule> trouverTous();
    Vehicule sauvegarder(Vehicule vehicule);
}
