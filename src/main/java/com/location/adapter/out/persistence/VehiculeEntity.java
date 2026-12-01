package com.location.adapter.out.persistence;

import com.location.domain.model.Categorie;
import com.location.domain.model.StatutVehicule;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vehicule")
public class VehiculeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String immatriculation;

    private String marque;

    private String modele;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categorie categorie;

    @Column(nullable = false)
    private int kilometrage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutVehicule statut;

    protected VehiculeEntity() {
        // requis par JPA
    }

    public VehiculeEntity(Long id, String immatriculation, String marque, String modele,
                          Categorie categorie, int kilometrage, StatutVehicule statut) {
        this.id = id;
        this.immatriculation = immatriculation;
        this.marque = marque;
        this.modele = modele;
        this.categorie = categorie;
        this.kilometrage = kilometrage;
        this.statut = statut;
    }

    public Long getId() {return id;}
    public String getImmatriculation() {return immatriculation;}
    public String getMarque() {return marque;}
    public String getModele() {return modele;}
    public Categorie getCategorie() {return categorie;}
    public int getKilometrage() {return kilometrage;}
    public StatutVehicule getStatut() {return statut;}
}
