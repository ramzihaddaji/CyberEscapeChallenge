# Cyber Escape Challenge — Frontend

Interface Angular 18 (composants standalone + signals, aucune dépendance UI) pour le backend `cyber-escape-backend`.

## Lancer en local (Windows)

```powershell
# 1. Backend démarré sur http://localhost:8080
# 2. Frontend
npm install
npm start          # http://localhost:4200
```

Le backend autorise `http://localhost:4200` (CORS). L'URL de l'API se règle dans
`src/environments/environment.ts` (dev) et `src/environments/environment.prod.ts` (prod : `/api`).

## Build & Tests

```powershell
npm run build      # Build production (0 erreur, 0 warning)
npm test           # Tests unitaires Karma/Jasmine (ChromeHeadless)
```

## Pages

| Route | Rôle |
|---|---|
| `/` | Saisie du pseudonyme → `POST /api/game/start` ; reprise d'une partie en cours |
| `/play` | Énigme du niveau courant, soumission, indices (−20 pts), timer, terminer la partie |
| `/result` | Score, énigmes résolues, indices, durée, copie du résultat |
| `/leaderboard` | Classement (`GET /api/leaderboard`) avec mise en évidence du joueur courant |

## Production (Docker)

`Dockerfile` + `nginx.conf` : nginx sert l'app (fallback SPA) et proxifie `/api` vers le service `backend`.
Le fichier `docker-compose.yml` à la racine orchestre `db` (MySQL 8.4) + `backend` + `frontend`.
