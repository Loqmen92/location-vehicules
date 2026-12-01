package com.location.adapter.out.persistence;

import com.location.domain.model.Client;

final class ClientMapper {

    private ClientMapper() {}

    static Client versDomaine(ClientEntity entity) {
        return new Client(entity.getId(), entity.getNom(), entity.getEmail(), entity.getNumeroPermis());
    }
}
