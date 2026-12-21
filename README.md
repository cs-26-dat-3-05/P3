# P3-Projekt

## Start systemet

Systemet kræver [Docker Desktop](https://www.docker.com/products/docker-desktop/)

1. Start Docker Desktop.
2. Åbn en terminal i projektets root directory og kør:

   ```bash
   docker compose up --build
   ```

3. Åbn <http://localhost:5173>, når loggen viser `Started Main`, og tryk på login-knappen.

Første opstart kan tage nogle minutter, fordi alt skal hentes. Advarsler om manglende `AZURE_`-variabler kan ignoreres. De bruges kun til Microsoft-login, som er slået fra på development branch.

| Hvad              | Adresse                                 |
| ----------------- | --------------------------------------- |
| Frontend          | <http://localhost:5173>                 |
| Mails (MailHog)   | <http://localhost:8025>                 |
| API-dokumentation | <http://localhost:8080/swagger-ui.html> |

Stop systemet med `Ctrl+C`. Kør `docker compose down -v` for at slette alle data og starte forfra.

## Kør testene

Når systemet kører kan man køre alle unit- og integrationstests med:

```bash
docker compose exec -e AZURE_TENANT_ID=common -e AZURE_CLIENT_ID=test -e AZURE_CLIENT_SECRET=test backend mvn verify
```

## Projektets opbygning

| Mappe       | Indhold                                   |
| ----------- | ----------------------------------------- |
| `backend/`  | REST API og jobs (Java 25, Spring Boot)   |
| `frontend/` | Webapplikation (React, TypeScript)        |
| `mocks/`    | Mock af Place2Books database (PostgreSQL) |
