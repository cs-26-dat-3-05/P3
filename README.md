# P3 Project

## Start the system

The system requires [Docker Desktop](https://www.docker.com/products/docker-desktop/)

1. Start Docker Desktop.
2. Open a terminal in the project's root directory and run:

   ```bash
   docker compose up --build
   ```

3. Open <http://localhost:5173> when the log shows `Started Main`, and press the login button.

The first start can take a few minutes because everything has to be downloaded. Warnings about missing `AZURE_` variables can be ignored. They are only used for Microsoft login, which is turned off for the development branch.

| What              | Address                                 |
| ----------------- | --------------------------------------- |
| Frontend          | <http://localhost:5173>                 |
| Mails (MailHog)   | <http://localhost:8025>                 |
| API documentation | <http://localhost:8080/swagger-ui.html> |

Stop the system with `Ctrl+C`. Run `docker compose down -v` to delete all data and start over.

## Run the tests

When the system is running, all unit and integration tests can be run with:

```bash
docker compose exec -e AZURE_TENANT_ID=common -e AZURE_CLIENT_ID=test -e AZURE_CLIENT_SECRET=test backend mvn verify
```

## Project structure

| Folder      | Contents                                   |
| ----------- | ------------------------------------------ |
| `backend/`  | REST API and jobs (Java 25, Spring Boot)   |
| `frontend/` | Web application (React, TypeScript)        |
| `mocks/`    | Mock of Place2Book's database (PostgreSQL) |
