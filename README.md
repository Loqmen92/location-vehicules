# Location de véhicules — architecture hexagonale, Kafka et Spring Batch

Service de location de véhicules qui illustre trois sujets :

- une **architecture hexagonale** stricte (ports et adapters), vérifiée automatiquement par ArchUnit ;
- de la **messagerie Kafka** : consommation des retours de véhicules, publication des factures et des retards, réessais et Dead Letter Topic ;
- des **traitements batch** Spring Batch : import CSV fault tolerant (chunk) et détection nocturne des retards (tasklet).

Le même cas d'utilisation est appelé indifféremment par l'API REST, par un consumer Kafka ou par un job batch : le métier ne dépend d'aucun canal d'entrée.

**Stack** : Java 25, Spring Boot 4.2, Spring Batch 6, Spring Kafka 4, Jackson 3, Hibernate 7, PostgreSQL 17, Apache Kafka (mode KRaft), JUnit 6, Mockito, ArchUnit.

## Règles métier

| Règle | Description | Où |
|---|---|---|
| R1 | Tarif journalier par catégorie : CITADINE 35 €, BERLINE 55 €, UTILITAIRE 70 € | `domain/model/Categorie` |
| R2 | Pas de réservation d'un véhicule hors service, ni sur une période déjà réservée | `Location.reserver()`, `LocationService.reserver()` |
| R3 | La date de début n'est pas dans le passé, la date de fin est après la date de début | `Location.reserver()` |
| R4 | Prix prévu = nombre de jours × tarif journalier | `Tarification.prixBase()` |
| R5 | Au retour : 200 km inclus par jour prévu, puis 0,25 €/km | `Tarification.supplementKilometrique()` |
| R6 | Retard : 1,5 × tarif journalier par jour de retard | `Tarification.penaliteRetard()` |
| R7 | Chaque nuit, les locations RESERVEE dont la date de fin est passée deviennent EN_RETARD | `LocationService.detecterRetards()` + `detecterRetardsJob` |
| R8 | Le kilométrage d'un véhicule ne diminue jamais | `Vehicule.kilometrageUpdate()` |

## Architecture

```
          ADAPTERS ENTRANTS                                      ADAPTERS SORTANTS
      (appellent l'application)                             (appelés par l'application)

 +------------------------+                                      +--------------------------+
 | REST                   |---+                              +-->| PostgreSQL (JPA)         |
 | adapter/in/web         |   |                              |   | adapter/out/persistence  |
 +------------------------+   |   +------------------------+  |   +--------------------------+
 +------------------------+   |   |      APPLICATION       |  |
 | Kafka consumer         |---+-->| port.in      port.out  |--+
 | adapter/in/kafka       |   |   |  +------------------+  |  |   +--------------------------+
 +------------------------+   |   |  |     DOMAINE      |  |  +-->| Kafka producer           |
 +------------------------+   |   |  |  règles R1..R8   |  |      | adapter/out/kafka        |
 | Spring Batch           |---+   |  |  (Java pur)      |  |      +--------------------------+
 | adapter/in/batch       |       |  +------------------+  |
 +------------------------+       +------------------------+

 Dépendances dans le code :   adapter --> application --> domaine
 Les adapters sortants IMPLÉMENTENT les interfaces port.out déclarées par l'application.
```

Règles vérifiées à chaque build par [`ArchitectureTest`](src/test/java/com/location/ArchitectureTest.java) :

- le domaine ne dépend ni de Spring, ni de `jakarta`, ni de Jackson, ni de `application`, ni des adapters ;
- l'application ne dépend pas des adapters ;
- un adapter entrant ne dépend jamais d'un adapter sortant.

### Arborescence

```
com.location
├── domain                      Java pur : modèle et règles métier
│   ├── model                   Vehicule, Client, Location, Categorie, statuts
│   ├── service                 Tarification (R4, R5, R6)
│   └── exception               DomaineException, IntrouvableException
├── application
│   ├── port.in                 cas d'utilisation (interfaces) et commandes (records)
│   ├── port.out                besoins vers l'extérieur : persistance, notification
│   └── service                 LocationService, FlotteService (@Transactional)
├── adapter
│   ├── in
│   │   ├── web                 contrôleurs REST, DTO, GestionErreurs (ProblemDetail), BatchController
│   │   ├── kafka               RetourVehiculeConsumer, RetourVehiculeMessage
│   │   └── batch               jobs d'import CSV et de détection des retards, planification
│   └── out
│       ├── persistence         entités JPA, repositories Spring Data, mappers, adaptateurs
│       └── kafka               KafkaNotificationAdapter, événements FactureEmise / RetardSignale
└── config                      Clock, topics et gestion d'erreurs Kafka, @EnableScheduling
```

## Prérequis

- Java 25
- Docker (PostgreSQL, Kafka et Kafka UI via `docker-compose.yaml`)
- Maven : utiliser le wrapper `./mvnw` fourni

| Service | Adresse |
|---|---|
| Application | http://localhost:8085 |
| PostgreSQL | localhost:5434 — base, utilisateur et mot de passe : `location` |
| Kafka | localhost:9092 (conteneur `kafka`) |
| Kafka UI | http://localhost:8080 |

## Lancement

```bash
docker compose up -d
./mvnw spring-boot:run
```

Au démarrage, le schéma est recréé et `data.sql` charge 2 clients et 3 véhicules (dont `AB-123-CD`, Renault Clio, CITADINE, 15 000 km, et un utilitaire hors service). Les données de démonstration sont donc réinitialisées à chaque redémarrage ; l'historique Spring Batch (tables `BATCH_*`) est conservé. Les topics Kafka sont créés automatiquement (3 partitions chacun).

## Exemples

Les dates ci-dessous sont à adapter : une réservation ne peut pas commencer dans le passé.

### REST

```bash
# Lister les véhicules
curl -s http://localhost:8085/api/vehicules

# Ajouter un véhicule (201)
curl -s -X POST http://localhost:8085/api/vehicules -H 'Content-Type: application/json' \
  -d '{"immatriculation":"ZZ-999-ZZ","marque":"Citroën","modele":"C3","categorie":"CITADINE","kilometrage":500}'

# Réserver la Clio 3 jours : 201, prixPrevu = 3 × 35 = 105
curl -s -i -X POST http://localhost:8085/api/locations -H 'Content-Type: application/json' \
  -d '{"vehiculeId":1,"clientId":1,"dateDebut":"2026-12-10","dateFin":"2026-12-13"}'

# Rejouer la même réservation : 409 (période déjà réservée)
# Réserver le véhicule 3 (hors service) : 409

# Consulter une location (404 si inconnue)
curl -s http://localhost:8085/api/locations/1
```

Les erreurs sont renvoyées au format `ProblemDetail` (RFC 9457) : 404 ressource introuvable, 409 règle métier non respectée, 400 données invalides (avec le détail par champ).

### Batch

```bash
# Import de data/vehicules.csv : 5 lignes lues, 3 véhicules ajoutés, 2 lignes ignorées
# (catégorie CABRIOLET inconnue, immatriculation AB-123-CD déjà présente)
curl -s -X POST 'http://localhost:8085/api/admin/batch/import-vehicules?fichier=vehicules.csv'
# {"executionId":1,"job":"importVehiculesJob","statut":"COMPLETED","lues":5,"ecrites":3,"ignorees":2,"detail":""}

# Détection des retards (R7)
curl -s -X POST http://localhost:8085/api/admin/batch/retards
```

Le paramètre `fichier` est relatif au répertoire d'import (`location.batch.repertoire-import`, par défaut `data/`) ; un chemin qui en sort est refusé. Les deux jobs sont aussi planifiés chaque nuit (import à 2 h, retards à 3 h, heure de Paris).

### Kafka

```bash
# Envoyer un retour (clé = id de location) : rendue le 14 au lieu du 13, 900 km parcourus
echo '1|{"locationId":1,"dateRetour":"2026-12-14","kilometrage":15900}' | \
  docker exec -i kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server localhost:9092 \
  --topic retours-vehicules --reader-property parse.key=true --reader-property key.separator='|'

# Lire la facture : 105 + 75 (300 km au-delà des 600 inclus) + 52,50 (1 jour de retard) = 232,50
docker exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 \
  --topic factures --from-beginning --formatter-property print.key=true --timeout-ms 5000

# Message invalide : envoyé directement dans le Dead Letter Topic, sans réessai
echo '2|ceci n est pas du JSON' | \
  docker exec -i kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server localhost:9092 \
  --topic retours-vehicules --reader-property parse.key=true --reader-property key.separator='|'

docker exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 \
  --topic retours-vehicules-dlt --from-beginning --formatter-property print.key=true --timeout-ms 5000
```

Gestion des erreurs du consumer ([`KafkaConfig`](src/main/java/com/location/config/KafkaConfig.java)) :

| Cas | Comportement |
|---|---|
| Message illisible (JSON invalide) | DLT immédiat, contenu d'origine conservé tel quel |
| Erreur métier (`DomaineException`, `IntrouvableException`) | DLT immédiat : réessayer donnerait le même résultat |
| Erreur technique (base indisponible...) | 2 nouvelles tentatives espacées d'1 s, puis DLT |
| Retour déjà traité (doublon) | ignoré : le retour est idempotent, aucune seconde facture |

Les en-têtes `kafka_dlt-*` du message en DLT indiquent l'exception, le topic, la partition et l'offset d'origine.

## Tests

```bash
docker compose up -d     # requis pour le test de démarrage du contexte
./mvnw clean test
```

24 tests :

| Test | Contenu |
|---|---|
| `domain/LocationTest`, `domain/TarificationTest` | règles du domaine, sans Spring |
| `application/LocationServiceTest` | Mockito et horloge fixe : refus d'un véhicule déjà réservé, retour idempotent, calcul de facture, kilométrage qui diminue, détection des retards |
| `application/FlotteServiceTest` | refus d'une immatriculation en double |
| `adapter/in/web/LocationControllerTest` | `@WebMvcTest` : contrat HTTP 201 / 409 / 400 / 404 |
| `ArchitectureTest` | règles de dépendances de l'hexagone (ArchUnit) |
| `LocationVehiculesApplicationTests` | démarrage complet du contexte avec PostgreSQL et Kafka |

## Pistes d'évolution

- **Pattern Outbox** : aujourd'hui l'événement Kafka est publié pendant la transaction base. Si la transaction échoue après l'envoi, Kafka a reçu un événement qui ne correspond à rien en base. Avec une table `outbox` écrite dans la même transaction et relayée vers Kafka (poller ou Debezium), base et messages restent cohérents.
- **Testcontainers** : démarrer PostgreSQL et Kafka depuis les tests d'intégration au lieu de dépendre de `docker compose`, et ajouter des tests d'intégration des jobs batch et du consumer.
- **Sécurité** : Spring Security avec OAuth2 / JWT, rôle d'administration obligatoire pour `/api/admin/**`, chiffrement et authentification Kafka (SASL/TLS), secrets hors du fichier de configuration.
- **Concurrence** : deux réservations simultanées du même véhicule peuvent passer le contrôle de chevauchement. Solution : verrou pessimiste sur le véhicule ou contrainte d'exclusion PostgreSQL sur la plage de dates.
- **Exploitation** : Flyway pour versionner le schéma (au lieu de `create-drop`), ShedLock ou ordonnanceur externe si plusieurs instances, rejeu outillé du DLT, `@RetryableTopic` pour des réessais non bloquants, Actuator et métriques Micrometer.
