package com.location.adapter.out.persistence;

import com.location.application.port.out.VehiculePersistancePort;
import com.location.domain.model.Vehicule;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class VehiculePersistanceAdapter implements VehiculePersistancePort {

    private final VehiculeJpaRepository repository;

    public VehiculePersistanceAdapter(VehiculeJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Vehicule> trouverParId(Long id) {
        return repository.findById(id).map(VehiculeMapper::versDomaine);
    }

    @Override
    public boolean existeParImmatriculation(String immatriculation) {
        return repository.existsByImmatriculation(immatriculation);
    }

    @Override
    public List<Vehicule> trouverTous() {
        return repository.findAll().stream().map(VehiculeMapper::versDomaine).toList();
    }

    @Override
    public Vehicule sauvegarder(Vehicule vehicule) {
        return VehiculeMapper.versDomaine(repository.save(VehiculeMapper.versEntite(vehicule)));
    }
}
