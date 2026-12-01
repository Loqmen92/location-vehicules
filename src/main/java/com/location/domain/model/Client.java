package com.location.domain.model;

import com.location.domain.exception.DomaineException;

public record Client(Long id, String nom, String email, String numeroPermis) {
    public Client {
        if (nom == null || nom.isBlank()) throw new DomaineException("Nom obligatoire");
        if (email == null || email.isBlank()) throw new DomaineException("Email obligatoire");
    }
}
