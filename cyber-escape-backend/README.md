# Cyber Escape Challenge — Backend

API REST Spring Boot 3.3.5 / Java 21 du mini-jeu d'évasion numérique (Nuit de l'Info, AMAN Technologies), persistée sous **MySQL 8** avec Flyway.
Sept énigmes à résoudre dans l'ordre : **SQL Injection → Chiffrement de César → Forensique de logs → XSS → Encodage Base64 → Hash MD5 → Phishing SMTP**.

## Prérequis

- Java 21, Maven 3.9+
- MySQL 8.x (local ou Docker)

## Lancer en local (Windows, profil `dev`)

1. Créez la base et l'utilisateur dans MySQL (`mysql -u root -p`) :
   ```sql
   CREATE DATABASE IF NOT EXISTS cyberescape CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE USER IF NOT EXISTS 'cyberescape'@'localhost' IDENTIFIED BY 'cyberescape';
   GRANT ALL PRIVILEGES ON cyberescape.* TO 'cyberescape'@'localhost';
   FLUSH PRIVILEGES;
   ```
   *(Ou via Docker : `docker run -d --name cyber-mysql -e MYSQL_DATABASE=cyberescape -e MYSQL_USER=cyberescape -e MYSQL_PASSWORD=cyberescape -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 mysql:8.4`)*

2. Lancez l'application (profil `dev` par défaut, `ddl-auto: validate`, Flyway crée le schéma `V1__init.sql` et `DataInitializer` insère les énigmes) :
   ```powershell
   .\run.ps1
   # ou : mvn spring-boot:run
   ```

3. Vérifiez :
   ```powershell
   curl http://localhost:8080/api/health
   ```

Swagger UI (dev) : `http://localhost:8080/swagger-ui.html`

## Tests

```powershell
mvn clean test      # JUnit 5 + Mockito + intégration (H2 en MODE=MySQL)
mvn package         # Build du JAR
```

## Docker (MySQL 8.4 + Backend)

```powershell
copy .env.example .env     # puis choisissez de vrais secrets (jamais .env dans Git)
docker compose up --build
```

Variables : `SPRING_PROFILES_ACTIVE`, `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `CORS_ALLOWED_ORIGINS`.
Le profil `prod` désactive Swagger, réduit les logs et active `server.forward-headers-strategy: native` pour le rate limiting derrière reverse proxy.

## Endpoints

| Méthode | Route | Description |
|---|---|---|
| GET | `/api/health` | Santé de l'API et de MySQL (`SELECT 1`) |
| POST | `/api/game/start` | Démarre une partie → `sessionId` + `sessionToken` (**affiché une seule fois**) |
| GET | `/api/game/{sessionId}` | Progression |
| POST | `/api/game/{sessionId}/hint` | Indice du niveau en cours (−20 pts, 2 max par niveau) |
| POST | `/api/game/{sessionId}/finish` | Termine la partie |
| GET | `/api/game/{sessionId}/result` | Résultat / score |
| GET | `/api/puzzles?sessionId=` | Niveaux et leur statut |
| GET | `/api/puzzles/{level}?sessionId=` | Énoncé (403 si verrouillé) |
| POST | `/api/puzzles/{puzzleId}/submit` | Soumet `{ "sessionId": "...", "answer": "..." }` |
| GET | `/api/leaderboard?limit=20` | Classement dédoublonné (score ↓, temps ↑) |

Toutes les routes liées à une session exigent l'en-tête `X-Session-Token`.

## Checklist de déploiement

- [ ] `.env` créé hors Git avec mots de passe forts
- [ ] `SPRING_PROFILES_ACTIVE=prod`
- [ ] `CORS_ALLOWED_ORIGINS` = URL exacte du frontend Angular (HTTPS)
- [ ] HTTPS via reverse proxy (`server.forward-headers-strategy: native` activé)
- [ ] Port MySQL `3306` non exposé publiquement
- [ ] `GET /api/health` et `/actuator/health` OK
- [ ] Sauvegarde MySQL planifiée
