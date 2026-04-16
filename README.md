# Earthquake Monitoring App

A project that tracks earthquake data from the USGS API and displays it in a web interface.

---

## Project Overview

This repository contains a full-stack application with:

- Frontend: React
- Backend: Spring Boot (Java 21)
- Database: PostgreSQL
- Containerization: Docker and Docker Compose

The app fetches earthquake data from the USGS API,filters and  stores it in PostgreSQL, and displays the stored records in a React UI.

---

## Features

- Fetch earthquake data from the external USGS API
- Persist earthquake records in PostgreSQL
- Display stored earthquakes in a React user interface
- Filter earthquake data by magnitude
- Delete earthquake records

---

## Prerequisites

Recommended:

- Docker Desktop

Optional manual setup:

- Node.js 20+
- Java 21
- Maven 3.9+

---

## Run with Docker

From the project root:

```bash
docker compose up --build
```

After startup:

- Frontend: http://localhost:3000
- Backend: http://localhost:8080

The backend uses PostgreSQL, and the database is configured through Docker Compose.

---

## Manual Setup

### Backend

1. Create a PostgreSQL database:

```sql
CREATE DATABASE earthquakedb;
```

2. Configure `earthquake-app-backend/src/main/resources/application-local.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/earthquakedb
spring.datasource.username=postgres
spring.datasource.password=yourpassword
usgs.api.url=https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/all_hour.geojson
```

3. Start the backend:

```bash
cd earthquake-app-backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The backend will run at:

- http://localhost:8080

### Frontend

```bash
cd earthquake-app-frontend
npm install
npm run dev
```

The frontend will run at:

- http://localhost:5173

---

## API Endpoints

Base URL: `http://localhost:8080/api`

- `GET /earthquakes` - Get all stored earthquakes
- `POST /earthquakes/fetch?minMag=2&after={timestamp}` - Fetch new data from the USGS API and store it
- `DELETE /earthquakes/{externalId}` - Delete an earthquake by external ID

---

## Project Structure

- `earthquake-app-backend/` - Spring Boot backend
- `earthquake-app-frontend/` - React frontend
- `docker-compose.yml` - Docker Compose configuration for backend, frontend, and database
