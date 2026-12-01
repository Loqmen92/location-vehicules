package com.location.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface VehiculeJpaRepository extends JpaRepository<VehiculeEntity, Long> {
    boolean existsByImmatriculation(String immatriculation);
}
