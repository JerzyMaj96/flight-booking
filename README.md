# Flight Booking

A simple flight booking system (CRUD) – internship assignment.

## Requirements
- Java 25
- Maven 3.9+
- Docker (PostgreSQL + Mailpit)

## Running the application
```bash
docker compose up -d
mvn spring-boot:run
```

- Swagger UI: http://localhost:8084/swagger-ui.html
- Sent emails preview (Mailpit): http://localhost:8028

## Design decisions

- **Reservation references Passenger and Flight** (`@ManyToOne`) instead of copying passenger data (name, email, phone). This keeps a single source of truth – updating a passenger's email is reflected in all their reservations.
- **Seat number belongs to Reservation, not Flight.** One flight has many seats, so a single seat number on the flight entity would not make sense.
- **Added `departureTime` to Flight.** The confirmation email must contain the departure date, which is not part of the original flight fields.
- **No double booking.** Seat availability is checked in the service layer (clear `409 Conflict` response) and additionally enforced by a database unique constraint on `(flight_id, seat_number)`, which protects against concurrent reservations of the same seat.
- **Flight number is unique per departure time**, not globally – the same flight number (e.g. LO123) operates on many dates.
- **"Has the flight already departed?" is derived, not stored.** `Reservation.getStatus()` returns `UPCOMING` or `DEPARTED` based on the flight's departure time, so the value is always up to date and cannot get out of sync with reality.
- **Phone numbers are required in international format** (e.g. `+48123456789`), because the passenger's country is unknown and a local number would be ambiguous.
- **Database schema is managed by Flyway**; Hibernate only validates it (`ddl-auto: validate`).