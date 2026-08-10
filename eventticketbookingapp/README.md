# Event Ticket Booking App

Spring Boot event ticket booking system with REST APIs, JWT authentication, Flyway migrations, validation, and a Bootstrap-based UI.

## Run Profiles

Default runtime profile is PostgreSQL:

```bash
./mvnw spring-boot:run
```

To connect with MySQL instead:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

To use the test profile:

```bash
./mvnw test
```

## Database

The schema is managed with Flyway in `src/main/resources/db/migration`.

The app validates the JPA model against the migrated schema on startup.

## UI

Open `http://localhost:8080/` after starting the app.

The landing page supports:

* user registration and login
* browsing events
* booking tickets with JWT
* loading admin summary data for admin users

## API Overview

* `POST /auth/register`
* `POST /auth/login`
* `GET /events`
* `POST /bookings`
* `GET /bookings/user/{userId}`
* `GET /admin/summary`
