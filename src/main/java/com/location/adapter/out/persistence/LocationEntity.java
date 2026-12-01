package com.location.adapter.out.persistence;

import com.location.domain.model.Categorie;
import com.location.domain.model.StatutLocation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Simples identifiants vers le véhicule et le client (pas de @ManyToOne) :
 * chaque agrégat est chargé et sauvegardé indépendamment.
 */
@Entity
@Table(name = "location", indexes = {
        @Index(name = "idx_location_vehicule", columnList = "vehicule_id"),
        @Index(name = "idx_location_statut_fin", columnList = "statut, date_fin")
})
public class LocationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vehicule_id", nullable = false)
    private Long vehiculeId;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categorie categorie;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Column(name = "prix_prevu", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixPrevu;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutLocation statut;

    @Column(name = "date_retour")
    private LocalDate dateRetour;

    @Column(name = "montant_final", precision = 10, scale = 2)
    private BigDecimal montantFinal;

    protected LocationEntity() {
        // requis par JPA
    }

    public LocationEntity(Long id, Long vehiculeId, Long clientId, Categorie categorie, LocalDate dateDebut,
                          LocalDate dateFin, BigDecimal prixPrevu, StatutLocation statut,
                          LocalDate dateRetour, BigDecimal montantFinal) {
        this.id = id;
        this.vehiculeId = vehiculeId;
        this.clientId = clientId;
        this.categorie = categorie;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.prixPrevu = prixPrevu;
        this.statut = statut;
        this.dateRetour = dateRetour;
        this.montantFinal = montantFinal;
    }

    public Long getId() {return id;}
    public Long getVehiculeId() {return vehiculeId;}
    public Long getClientId() {return clientId;}
    public Categorie getCategorie() {return categorie;}
    public LocalDate getDateDebut() {return dateDebut;}
    public LocalDate getDateFin() {return dateFin;}
    public BigDecimal getPrixPrevu() {return prixPrevu;}
    public StatutLocation getStatut() {return statut;}
    public LocalDate getDateRetour() {return dateRetour;}
    public BigDecimal getMontantFinal() {return montantFinal;}
}
