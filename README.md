# TripAdvisor App

## About the project

TripAdvisor App is an application that allows users to check the current weather and discover tourist attractions based on a provided location.

The application integrates with the following external APIs:

| Data type                                                      | Source                                                           |
|----------------------------------------------------------------|------------------------------------------------------------------|
| Current weather                                                | [OpenWeatherMap](https://api.openweathermap.org)                 |
| Location data (latitude/longitude, voivodeship/region, etc.)   | [Open-Meteo Geocoding API](https://geocoding-api.open-meteo.com) |
| Tourist attractions / points of interest                       | [Geoapify](https://api.geoapify.com)                             |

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

### Start the application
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
