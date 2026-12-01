package com.location.application.port.in;

import com.location.domain.model.Location;
import com.location.domain.model.Vehicule;

import java.util.List;

public interface ConsultationUseCase {
    List<Vehicule> listerVehicules();
    Location trouverLocation(Long id);
}
