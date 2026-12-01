package com.location.application;

import com.location.application.port.in.AjouterVehiculeCommande;
import com.location.application.port.out.VehiculePersistancePort;
import com.location.application.service.FlotteService;
import com.location.domain.exception.DomaineException;
import com.location.domain.model.Categorie;
import com.location.domain.model.StatutVehicule;
import com.location.domain.model.Vehicule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FlotteServiceTest {

    @Mock VehiculePersistancePort vehicules;
    @InjectMocks FlotteService service;

    private final AjouterVehiculeCommande commande =
            new AjouterVehiculeCommande("GH-111-AA", "Peugeot", "208", Categorie.CITADINE, 12_000);

    @Test
    void ajouter_creeUnVehiculeDisponible() {
        when(vehicules.existeParImmatriculation("GH-111-AA")).thenReturn(false);
        when(vehicules.sauvegarder(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Vehicule vehicule = service.ajouter(commande);

        assertEquals(StatutVehicule.DISPONIBLE, vehicule.getStatutVehicule());
    }

    @Test
    void ajouter_refuseUneImmatriculationEnDouble() {
        when(vehicules.existeParImmatriculation("GH-111-AA")).thenReturn(true);

        assertThrows(DomaineException.class, () -> service.ajouter(commande));
        verify(vehicules, never()).sauvegarder(any());
    }
}
