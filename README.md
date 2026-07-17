# TripAdvisor App

## About the project

TripAdvisor App is an application that allows users to check the current weather and discover tourist attractions based on a provided location.

The application integrates with the following external APIs:

| Data type                                                      | Source                                                             |
|----------------------------------------------------------------|--------------------------------------------------------------------|
| Current weather                                                | [OpenWeatherMap](https://api.openweathermap.org)                   |
| Location data (latitude/longitude, voivodeship/region, etc.)   | [Open-Meteo Geocoding API](https://geocoding-api.open-meteo.com)   |
| Tourist attractions / points of interest                       | [Geoapify](https://api.geoapify.com)                               |


## Authorization

The application is divided into two parts: public endpoints (accessible without login) and protected endpoints, which require user registration and Bearer token (JWT) authorization.

### Public Endpoints (FREE)

The following endpoints are accessible without authentication:

- `/auth/ping`
- `/auth/user`
- `/auth/token`
- `/advices/**`
- `/localization/**`
- `/trip/**`
- `/weather/**`
- `/health/**`
- `/localization-db/ping`
- `/user/ping`
- `/routing/ping`

### Endpoints Requiring Authorization

To access the remaining endpoints, you need to:
1. Register a user (`/auth/user`).
2. Obtain a JWT token (`/auth/token`).
3. Include the token in the `Authorization: Bearer <token>` header with every request.

**Note:** the `localization-db`, `user`,`routing` controllers only expose `/ping` and `auth` expose `/ping`,`/user`,`/token` publicly — all other endpoints in these controllers require authorization:

- `/localization-db/**`
- `/user/**`
- `/auth/**`
- `/routing/**`

Additionally, some endpoints require a specific role:

- `/auth/user/**` — requires `ROLE_USER`
- `/auth/admin/**` — requires `ROLE_ADMIN`

## Requirements

- [Docker](https://www.docker.com/get-started)
- [Docker Compose](https://docs.docker.com/compose/install/)
- API keys for:
    - [OpenWeatherMap](https://openweathermap.org/api) — required for weather data
    - [Geoapify](https://www.geoapify.com/) — required for tourist attractions data

> Open-Meteo Geocoding API does not require an API key.

Generated API keys should be placed in the application's environment configuration (e.g. `.env` file or `application.properties`) before running the application.

---

## Running the Application

## Running the Application Locally

1. Start the database (PostgreSQL) in a container:

```bash
   docker compose up -d --no-deps postgres
```

2. Add the `local` profile to your run configuration.

3. Run the application.

### Start the application in container
```bash
docker compose up --build
```

### Stop the application
```bash
docker compose down
```

### Stop the application and reset the database
```bash
docker compose down -v
```

---

## Database

### Run a query on the database
```bash
docker exec -it tripadvisorapp-postgres-1 psql -U user -d tripadvisor -c "Query;"
```

Example:
```bash
docker exec -it tripadvisorapp-postgres-1 psql -U user -d tripadvisor -c "SELECT * FROM cities;"
```

---

## Swagger UI

API documentation is available after starting the application:

```
http://localhost:8080/swagger-ui/index.html
```

## Postman collection

To download collection run application copy link and paste in Postman as IMPORT

```
http://localhost:8080/v3/api-docs
```
