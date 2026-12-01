package com.location.domain.model;

import com.location.domain.exception.DomaineException;

public class Vehicule {

    private final Long id;
    private final String immatriculation;
    private final String marque;
    private final String modele;
    private final Categorie categorie;
    private int kilometrage;
    private StatutVehicule statutVehicule;

    public Vehicule(Long id, String immatriculation, String marque, String modele, Categorie categorie, int kilometrage, StatutVehicule statutVehicule) {
        if (immatriculation == null || immatriculation.isBlank()) {
            throw new DomaineException("immatriculation obligatoire");
        }
        if (kilometrage < 0) {
            throw new DomaineException("kilometrage négatif impossible");
        }
        this.id = id;
        this.immatriculation = immatriculation;
        this.marque = marque;
        this.modele = modele;
        this.categorie = categorie;
        this.kilometrage = kilometrage;
        this.statutVehicule = statutVehicule;
    }

    public static Vehicule nouveau(String immatriculation, String marque, String modele, Categorie categorie, int kilometrage) {
        return new Vehicule(null, immatriculation, marque, modele, categorie, kilometrage, StatutVehicule.DISPONIBLE);
    }

    public boolean estLouable() {return statutVehicule == StatutVehicule.DISPONIBLE;}

    //R8 Le kilométrage d'un véhicule ne peut jamais diminuer
    public void kilometrageUpdate(int nouvauxKilometrage) {
        if (nouvauxKilometrage < this.kilometrage) {
            throw new DomaineException("kilometrage ne peut pas diminuer");
        }
        this.kilometrage = nouvauxKilometrage;
    }

    public Long getId() {return id;}
    public String getImmatriculation() {return immatriculation;}
    public String getMarque() {return marque;}
    public String getModele() {return modele;}
    public Categorie getCategorie() {return categorie;}
    public int getKilometrage() {return kilometrage;}
    public StatutVehicule getStatutVehicule() {return statutVehicule;}
}
