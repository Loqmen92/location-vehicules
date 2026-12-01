package com.location.adapter.out.persistence;

import com.location.application.port.out.ClientPersistancePort;
import com.location.domain.model.Client;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ClientPersistanceAdapter implements ClientPersistancePort {

    private final ClientJpaRepository repository;

    public ClientPersistanceAdapter(ClientJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Client> trouverParId(Long id) {
        return repository.findById(id).map(ClientMapper::versDomaine);
    }
}
