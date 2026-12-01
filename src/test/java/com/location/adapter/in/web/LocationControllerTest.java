package com.location.adapter.in.web;

import com.location.application.port.in.ConsultationUseCase;
import com.location.application.port.in.ReserverVehiculeUseCase;
import com.location.domain.exception.DomaineException;
import com.location.domain.exception.IntrouvableException;
import com.location.domain.model.Categorie;
import com.location.domain.model.Location;
import com.location.domain.model.StatutLocation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Teste uniquement l'adaptateur web : les cas d'utilisation sont simulés.
 */
@WebMvcTest(LocationController.class)
class LocationControllerTest {

    private static final String RESERVATION = """
            {"vehiculeId": 1, "clientId": 1, "dateDebut": "2030-01-10", "dateFin": "2030-01-13"}
            """;

    @Autowired MockMvcTester mvc;
    @MockitoBean ReserverVehiculeUseCase reserverVehicule;
    @MockitoBean ConsultationUseCase consultation;

    @Test
    void reserver_renvoie201AvecLAdresseDeLaLocation() {
        when(reserverVehicule.reserver(any())).thenReturn(new Location(7L, 1L, 1L, Categorie.CITADINE,
                LocalDate.of(2030, 1, 10), LocalDate.of(2030, 1, 13), StatutLocation.RESERVEE,
                new BigDecimal("105"), null, null));

        assertThat(mvc.post().uri("/api/locations").contentType(MediaType.APPLICATION_JSON).content(RESERVATION))
                .hasStatus(HttpStatus.CREATED)
                .hasHeader(HttpHeaders.LOCATION, "/api/locations/7")
                .bodyJson().extractingPath("$.prixPrevu").isEqualTo(105);
    }

    @Test
    void reserver_regleMetierViolee_renvoie409() {
        when(reserverVehicule.reserver(any())).thenThrow(new DomaineException("déjà réservé"));

        assertThat(mvc.post().uri("/api/locations").contentType(MediaType.APPLICATION_JSON).content(RESERVATION))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson().extractingPath("$.detail").isEqualTo("déjà réservé");
    }

    @Test
    void reserver_champManquant_renvoie400() {
        assertThat(mvc.post().uri("/api/locations").contentType(MediaType.APPLICATION_JSON)
                .content("{\"vehiculeId\": 1}"))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().extractingPath("$.erreurs.clientId").isNotNull();
    }

    @Test
    void trouver_locationInconnue_renvoie404() {
        when(consultation.trouverLocation(99L)).thenThrow(new IntrouvableException("Location 99 introuvable"));

        assertThat(mvc.get().uri("/api/locations/99")).hasStatus(HttpStatus.NOT_FOUND);
    }
}
