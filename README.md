# ms-auto-ecole — Application Microservices Spring Boot 4.2.0

Mini-projet **5ème année Génie Logiciel** — Gestion d'une Auto-École selon une architecture Microservices complète.

## Architecture (8 microservices)

| Service | Port | Rôle | Base de données |
| :--- | :--- | :--- | :--- |
| `config-service` | `9999` | Spring Cloud Config Server (`native`, configs centralisées) | — |
| `discovery-service` | `8761` | Netflix Eureka Server (service registry) | — |
| `gateway-service` | `8888` | Spring Cloud Gateway WebFlux (routage dynamique + validation JWT HS512) | — |
| `auth-service` | `8085` | Authentification, inscription, gestion des rôles & génération JWT | `db_auth` (Flyway) |
| `candidat-service` | `8081` | Candidats & catégories de permis (`@ManyToMany`, DTO, N+1, pagination) | `db_candidat` (Flyway) |
| `moniteur-service` | `8082` | Moniteurs & véhicules-école (`@ManyToOne`, DTO, N+1, pagination) | `db_moniteur` (Flyway) |
| `seance-service` | `8083` | Séances de code/conduite (OpenFeign synchrone + RabbitMQ producteur) | `db_seance` (Flyway) |
| `notification-service` | `8084` | Consommateur RabbitMQ : persistance BD + envoi emails réels (Mailpit) | `db_notification` (Flyway) |

## Prérequis & Infrastructure (Docker)

```bash
docker compose up -d
```

Services démarrés automatiquement :
- **MySQL 8.4** : `localhost:3306` (`root` / `root`) — crée les 5 bases `db_auth`, `db_candidat`, `db_moniteur`, `db_seance`, `db_notification`
- **RabbitMQ** : AMQP `localhost:5672` | Interface Web `http://localhost:15672` (`guest` / `guest`)
- **Mailpit** : SMTP `localhost:1025` | Interface Web `http://localhost:8025` (visualisation des emails envoyés)

## Ordre de démarrage des microservices

1. `config-service` (`9999`)
2. `discovery-service` (`8761`)
3. `gateway-service` (`8888`)
4. `auth-service` (`8085`)
5. `candidat-service` (`8081`)
6. `moniteur-service` (`8082`)
7. `notification-service` (`8084`)
8. `seance-service` (`8083`)

## Comptes de démonstration

| Username | Password | Rôles |
| :--- | :--- | :--- |
| `admin` | `admin123` | `ADMIN`, `USER` |
| `user1` | `user123` | `USER` |

## Scénario rapide de démonstration (via Gateway `http://localhost:8888`)

1. **Sans JWT** → `GET http://localhost:8888/candidat-service/api/candidats` → **`401 Unauthorized`**
2. **Authentification** → `POST http://localhost:8888/auth-service/auth/login`
   ```json
   { "username": "admin", "password": "admin123" }
   ```
   → Récupérer le champ `access-token`
3. **Avec JWT (`Authorization: Bearer <token>`)** :
   - `GET http://localhost:8888/candidat-service/api/candidats` → **`200 OK`** (DTO + `@EntityGraph`)
   - `GET http://localhost:8888/candidat-service/api/candidats/page?page=0&size=2` → **`200 OK`** (Pagination)
   - `GET http://localhost:8888/moniteur-service/api/moniteurs` → **`200 OK`**
   - `POST http://localhost:8888/seance-service/api/seances` :
     ```json
     {
       "dateSeance": "2027-01-15 10:00:00",
       "typeSeance": "CONDUITE",
       "candidatId": 1,
       "moniteurId": 1
     }
     ```
     → **`201 Created`** : vérifie candidat & moniteur via **OpenFeign** (synchrone) + publie `SeanceEvent` sur **RabbitMQ** (asynchrone)
   - Refaire la même requête → **`409 Conflict`** (anti-chevauchement horaire)
   - Ouvrir **Mailpit** (`http://localhost:8025`) → 2 emails reçus (candidat + moniteur) !
   - `GET http://localhost:8888/notification-service/api/notifications` → notifications persistées en MySQL !
4. **Rôle `USER`** : se connecter avec `user1` / `user123` :
   - `GET` autorisé (`200 OK`)
   - `POST` interdit (**`403 Forbidden`** grâce à `@PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")`)

## Documentation Swagger (avec bouton Authorize JWT)

- Auth : `http://localhost:8085/swagger-ui.html`
- Candidat : `http://localhost:8081/swagger-ui.html`
- Moniteur : `http://localhost:8082/swagger-ui.html`
- Séance : `http://localhost:8083/swagger-ui.html`
- Notification : `http://localhost:8084/swagger-ui.html`
