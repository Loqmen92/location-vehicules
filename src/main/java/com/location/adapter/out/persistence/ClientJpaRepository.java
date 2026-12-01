package com.location.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface ClientJpaRepository extends JpaRepository<ClientEntity, Long> {
}
