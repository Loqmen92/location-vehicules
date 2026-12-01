package com.location.adapter.out.persistence;

import com.location.application.port.out.LocationPersistancePort;
import com.location.domain.model.Location;
import com.location.domain.model.StatutLocation;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
public class LocationPersistanceAdapter implements LocationPersistancePort {

    private final LocationJpaRepository repository;

    public LocationPersistanceAdapter(LocationJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Location> trouverParId(Long id) {
        return repository.findById(id).map(LocationMapper::versDomaine);
    }

    @Override
    public List<Location> trouverParVehicule(Long vehiculeId) {
        return repository.findByVehiculeId(vehiculeId).stream().map(LocationMapper::versDomaine).toList();
    }

    @Override
    public List<Location> trouverReserveesAvecFinAvant(LocalDate date) {
        return repository.findByStatutAndDateFinBefore(StatutLocation.RESERVEE, date).stream()
                .map(LocationMapper::versDomaine).toList();
    }

    @Override
    public Location sauvegarder(Location location) {
        return LocationMapper.versDomaine(repository.save(LocationMapper.versEntite(location)));
    }
}
