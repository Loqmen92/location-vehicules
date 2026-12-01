package com.location.domain.model;

import com.location.domain.exception.DomaineException;
import com.location.domain.service.Tarification;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Location {
    private final Long id;
    private final Long vehiculeId;
    private final Long clientId;
    private final Categorie categorie;
    private final LocalDate dateDebut;
    private final LocalDate dateFin;
    private final BigDecimal prixPrevu;
    private StatutLocation statutLocation;
    private LocalDate dateRetour;
    private BigDecimal montantFinal;


    public Location(Long id, Long vehiculeId, Long clientId, Categorie categorie, LocalDate dateDebut, LocalDate dateFin, StatutLocation statutLocation, BigDecimal prixPrevu,
                    LocalDate dateRetour, BigDecimal montantFinal) {
        this.id = id;
        this.vehiculeId = vehiculeId;
        this.clientId = clientId;
        this.categorie = categorie;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.statutLocation = statutLocation;
        this.prixPrevu = prixPrevu;
        this.dateRetour = dateRetour;
        this.montantFinal = montantFinal;
    }

    //R2 On ne peut pas réserver un véhicule hors service, ni sur une période où il est déjà réservé
    //R3 La date de début ne peut pas être dans le passé, et la date de fin doit être après la date de début

    public static Location reserver(Vehicule vehicule, Client client, LocalDate debut, LocalDate fin, LocalDate ojd) {
        if (!vehicule.estLouable()) {
            throw new DomaineException("Le véhicule " + vehicule.getImmatriculation() + " est hors service");
        }
        if (debut.isBefore(ojd)) {
            throw new DomaineException("La date de début est dans le passé");
        }
        if (!fin.isAfter(debut)) {
            throw new DomaineException("La date de fin doit être après la date de début");
        }
        BigDecimal prix = Tarification.prixBase(vehicule.getCategorie(), Tarification.nombreDeJours(debut, fin));
        return new Location(null, vehicule.getId(), client.id(), vehicule.getCategorie(), debut, fin, StatutLocation.RESERVEE, prix, null, null);
    }

    public boolean chevauche(LocalDate debut, LocalDate fin) {
        return debut.isBefore(dateFin) && fin.isAfter(dateDebut);
    }

    public boolean isActive() {
        return statutLocation != StatutLocation.TERMINEE;
    }

    public boolean isTerminee() {
        return statutLocation == StatutLocation.TERMINEE;
    }

    public boolean marquerEnRetard(LocalDate aujourdhui) {
        if (statutLocation == StatutLocation.RESERVEE && aujourdhui.isAfter(dateFin)) {
            statutLocation = StatutLocation.EN_RETARD;
            return true;
        }
        return false;
    }

    public void terminer(LocalDate dateRetour, int kmParcourus) {
        if (isTerminee()) throw new DomaineException("Location " + id + " déjà terminée");
        if (kmParcourus < 0) throw new DomaineException("Kilomètres parcourus négatifs");
        this.dateRetour = dateRetour;
        this.montantFinal = Tarification.facture(categorie, dateDebut, dateFin, dateRetour, kmParcourus);
        this.statutLocation = StatutLocation.TERMINEE;
    }

    public Long getId() {return id;}
    public Long getVehiculeId() {return vehiculeId;}
    public Long getClientId() {return clientId;}
    public Categorie getCategorie() {return categorie;}
    public LocalDate getDateDebut() {return dateDebut;}
    public LocalDate getDateFin() {return dateFin;}
    public BigDecimal getPrixPrevu() {return prixPrevu;}
    public StatutLocation getStatutLocation() {return statutLocation;}
    public LocalDate getDateRetour() {return dateRetour;}
    public BigDecimal getMontantFinal() {return montantFinal;}
}
