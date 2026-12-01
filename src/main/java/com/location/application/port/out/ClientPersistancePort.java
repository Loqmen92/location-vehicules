package com.location.application.port.out;

import com.location.domain.model.Client;

import java.util.Optional;

public interface ClientPersistancePort {
    Optional<Client> trouverParId(Long id);
}
