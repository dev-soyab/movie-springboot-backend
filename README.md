# Movie Spring Boot Backend

REST API for managing movies, theaters, showtimes, users, and bookings. The application is built with Spring Boot, Java, Maven, Spring Data JPA, and PostgreSQL.

## Requirements

- Java 17 or later
- PostgreSQL
- The Maven Wrapper included in this repository

## Configure the application

Create a PostgreSQL database named `moviedb`. Copy the variable names from `.env.example` into your local shell or deployment environment and provide your own values. Spring Boot does not load `.env` files automatically.

For local development in PowerShell:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/moviedb"
$env:SPRING_DATASOURCE_USERNAME = "postgres"
$env:SPRING_DATASOURCE_PASSWORD = "<your-password>"
$env:JWT_SECRET = "<at-least-32-random-bytes>"
$env:MAIL_USERNAME = "<your-mail-account>"
$env:MAIL_PASSWORD = "<your-provider-app-password>"
$env:APP_FRONTEND_URL = "http://localhost:3000"
$env:APP_CORS_ALLOWED_ORIGINS = "http://localhost:3000"
```

`JWT_SECRET`, `SPRING_DATASOURCE_PASSWORD`, `MAIL_USERNAME`, and `MAIL_PASSWORD` are required. Keep real credentials in your deployment platform's secret manager; never commit them. The example file contains placeholders only.

Hibernate is currently configured with `spring.jpa.hibernate.ddl-auto=update`, which updates the schema automatically. This is convenient for development; use a versioned database migration tool such as Flyway or Liquibase before production.

## Run locally

From the project root on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Or build and run the executable JAR:

```powershell
.\mvnw.cmd clean package
java -jar target\movie-springboot-backend-0.0.1-SNAPSHOT.jar
```

The API is served on port `8080` by default.

## Build and test

```powershell
.\mvnw.cmd clean verify
```

## API overview

| Resource | Base path |
| --- | --- |
| Movies | `/api/movies` |
| Theaters | `/api/theaters` |
| Showtimes | `/api/showtimes` |
| Bookings | `/api/bookings` |
| Authentication and users | `/api/auth` |

Most resources provide CRUD endpoints. For available operations and request/response fields, see the controllers under `src/main/java/com/project/movie/controller`.

## Deployment

For deployment, set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `JWT_SECRET`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `APP_FRONTEND_URL`, and `APP_CORS_ALLOWED_ORIGINS` through the platform's environment/secrets configuration. `APP_CORS_ALLOWED_ORIGINS` is a comma-separated list of exact frontend origins. Optionally set `PORT`, `JWT_EXPIRATION_MS`, `MAIL_HOST`, and `MAIL_PORT`. The database hostname must be reachable from the application; `localhost` refers to the application container itself. This repository does not currently include a Dockerfile or Kubernetes manifests.
