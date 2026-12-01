package com.location.adapter.out.persistence;

import com.location.domain.model.StatutLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

interface LocationJpaRepository extends JpaRepository<LocationEntity, Long> {
    List<LocationEntity> findByVehiculeId(Long vehiculeId);
    List<LocationEntity> findByStatutAndDateFinBefore(StatutLocation statut, LocalDate date);
}
