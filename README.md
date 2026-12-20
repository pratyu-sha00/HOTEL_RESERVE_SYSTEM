# Hotel Reservation System

A Java 21 and Spring Boot web application for managing hotel rooms, guests,
reservations, check-in/check-out, extra services, and invoices.

## Technology

- Java 21 and Spring Boot
- Maven, Spring Web, Spring Data JPA, and Thymeleaf
- H2 file-based database
- HTML, CSS, and JavaScript
- JUnit 5 through Spring Boot Test

## Project layout

```text
src/main/java/com/example/hotel/
  controller/    Web routes and page model preparation
  exception/     Domain exceptions and user-facing error handling
  model/         JPA entities and the room class hierarchy
  repository/    Spring Data JPA repositories
  service/       Reservation, availability, and billing rules
src/main/resources/
  templates/     Thymeleaf pages
  static/        CSS and JavaScript
src/test/java/   Focused business-logic tests
```

## Application modules

1. **Room hierarchy:** `Room` is an abstract JPA entity. `StandardRoom`,
   `DeluxeRoom`, and `SuiteRoom` inherit its encapsulated room number, room
   type, rate, and status; each overrides its room description.
2. **Booking and availability:** date-range searches and reservations reject
   overlapping stays (a checkout on the next guest's check-in date is allowed).
   Staff can check in and check out guests from booking records.
3. **Billing:** invoices calculate nightly room charges, food/laundry/room
   service, 10% tax, and a final total. The sample tax rate is defined in
   `BillingService` so it can be adjusted to match your course/project rules.
4. **Guest records and exceptions:** guest details, bookings, and services are
   stored with JPA relationships. Validation and domain exceptions produce
   readable error pages.

The application seeds ten sample rooms on first run. Guests and bookings you
add are saved in the file-based database under `data/` and remain after restart.
Additional-service unit prices are entered by the staff member when recording
the service.

## Running

Install a Java 21 JDK and set `JAVA_HOME` to its installation directory, then run
the application with the included Maven Wrapper:

```text
.\mvnw.cmd spring-boot:run
```

Run focused and web integration tests with:

```text
.\mvnw.cmd test
```

The dashboard is served at `http://localhost:8080`. H2 console is available at
`http://localhost:8080/h2-console` with JDBC URL `jdbc:h2:file:./data/hotel-reservations`,
username `sa`, and an empty password.

## Main pages

- `/` — dashboard and hotel summary
- `/availability` — search rooms by check-in/check-out date
- `/rooms` — room inventory and room creation
- `/guests` — guest registration and directory
- `/bookings/new` — create a reservation
- `/bookings` — reservation records and check-in/check-out actions
- `/bookings/{id}/invoice` — invoice, extra services, and print view
