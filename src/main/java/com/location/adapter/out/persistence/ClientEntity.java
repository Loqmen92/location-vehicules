package com.location.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "client")
public class ClientEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String email;

    @Column(name = "numero_permis")
    private String numeroPermis;

    protected ClientEntity() {
        // requis par JPA
    }

    public ClientEntity(Long id, String nom, String email, String numeroPermis) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.numeroPermis = numeroPermis;
    }

    public Long getId() {return id;}
    public String getNom() {return nom;}
    public String getEmail() {return email;}
    public String getNumeroPermis() {return numeroPermis;}
}
