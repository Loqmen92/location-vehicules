package com.location.adapter.out.persistence;

import com.location.domain.model.Vehicule;

final class VehiculeMapper {

    private VehiculeMapper() {}

    static Vehicule versDomaine(VehiculeEntity entity) {
        return new Vehicule(entity.getId(), entity.getImmatriculation(), entity.getMarque(), entity.getModele(),
                entity.getCategorie(), entity.getKilometrage(), entity.getStatut());
    }

    static VehiculeEntity versEntite(Vehicule vehicule) {
        return new VehiculeEntity(vehicule.getId(), vehicule.getImmatriculation(), vehicule.getMarque(),
                vehicule.getModele(), vehicule.getCategorie(), vehicule.getKilometrage(), vehicule.getStatutVehicule());
    }
}
