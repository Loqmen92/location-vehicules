package com.location.application.port.out;

import com.location.domain.model.Location;

/**
 * Prévenir le reste du SI. L'application ne sait pas que c'est Kafka derrière.
 */
public interface NotificationPort {
    void factureEmise(Location location);
    void retardSignale(Location location);
}
