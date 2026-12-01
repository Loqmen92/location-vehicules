package com.location.adapter.in.batch;

/**
 * Une ligne brute du fichier CSV : tout est texte, la conversion se fait dans le processor
 * pour pouvoir ignorer proprement une ligne invalide.
 */
public record VehiculeCsv(String immatriculation, String marque, String modele, String categorie, String kilometrage) {
}
