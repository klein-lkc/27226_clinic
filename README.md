# Kigali Clinic: JPA & JPQL

A Spring Boot REST API for managing a clinic (patients, doctors, offices, specializations and appointments), extended with 12 query features built with **Spring Data JPA derived queries** and **JPQL**, plus 2 bonus features.

Built for the *Web Technology and Internet* course at AUCA (Adventist University of Central Africa), Kigali.

## Tech stack

- Java 21
- Spring Boot 4.1.1 (Spring Web MVC, Spring Data JPA / Hibernate)
- PostgreSQL
- Maven
- Postman for testing

## Domain model

| Entity | Key relationships |
|---|---|
| `Patient` | one-to-many with `Appointment` |
| `Doctor` | one-to-one with `Office`, many-to-many with `Specialization`, one-to-many with `Appointment` |
| `Office` | one-to-one with `Doctor` |
| `Specialization` | many-to-many with `Doctor` |
| `Appointment` | many-to-one with `Patient` and `Doctor`; has an `AppointmentStatus` |

`AppointmentStatus`: `PENDING`, `SCHEDULED`, `CONFIRMED`, `COMPLETED`, `CANCELLED`.

Each entity has full CRUD through a layered design: **Controller → Service → Repository**. Services return a list, an object or a `String` message (no DTOs, no try/catch).

Bidirectional relations use `@JsonIgnore` on the inverse (`mappedBy`) side to avoid infinite JSON recursion.

## Implemented features

### Part A: derived queries (method name only)

| ID | Feature | Endpoint |
|---|---|---|
| A1 | Patients by last name (case-insensitive, sorted by first name) | `GET /api/patients/by-last-name?lastName=uwase` |
| A2 | Appointments by status (earliest first) | `GET /api/appointments/by-status?status=SCHEDULED` |
| A3 | Appointments in a date range (inclusive) | `GET /api/appointments/between?start=2026-10-01&end=2026-10-31` |
| A4 | No double booking: `409 CONFLICT` if the doctor already has a non-cancelled appointment on that date | `POST /api/appointments/save` |

Techniques: `IgnoreCase`, `OrderBy...Asc`, enum parameters, `Between`, `existsBy...And...Not`.

### Part B: JPQL with joins

| ID | Feature | Endpoint |
|---|---|---|
| B1 | Doctors by specialization (case-insensitive) | `GET /api/doctors/by-specialization?name=cardiology` |
| B2 | Doctors without an office (sorted by last name) | `GET /api/doctors/without-office` |
| B3 | Specializations nobody holds | `GET /api/specializations/unused` |
| B4 | Patients of a doctor, each listed once; `404` if the doctor does not exist | `GET /api/patients/of-doctor/{doctorId}` |

Techniques: `JOIN` on a collection, `LOWER`, `IS NULL`, `IS EMPTY`, `DISTINCT`, path navigation.

### Part C: aggregates and bulk updates

| ID | Feature | Endpoint |
|---|---|---|
| C1 | Appointment count per status | `GET /api/appointments/stats/by-status` |
| C2 | Frequent patients (at least `min` appointments, most first) | `GET /api/patients/frequent?min=3` |
| C3 | Busiest office (name, number, count); "No appointments yet" when empty | `GET /api/offices/busiest` |
| C4 | Cancel all of a doctor's appointments on a date, except `COMPLETED`; returns the real count | `PATCH /api/appointments/cancel-day?doctorId=...&date=2026-10-20` |

Techniques: `GROUP BY`, `COUNT`, `HAVING`, `ORDER BY COUNT DESC`, three-way join (Appointment → Doctor → Office), `Pageable` to return only the top row, `@Modifying` `UPDATE` with `@Transactional` on the service method.

### Bonus

| Feature | Endpoint |
|---|---|
| Appointments page by page (`Page<Appointment>` with total pages and total elements) | `GET /api/appointments/page?page=0&size=5&sort=appointmentDate,desc` |
| Delete cancelled appointments before a date (single JPQL `DELETE`) | `DELETE /api/appointments/cancelled-before?date=2026-10-15` |

## Getting started

### Prerequisites

- JDK 21
- PostgreSQL running locally with a database named `clinics`
- Postman

### Configuration

Edit `src/main/resources/application.properties` with your own PostgreSQL credentials. Do not commit real passwords: use environment variables or keep the file out of version control.

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/clinics
spring.datasource.username=<your-username>
spring.datasource.password=<your-password>
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
server.port=8080
```

### Run

```bash
./mvnw spring-boot:run
```

The API is then available at `http://localhost:8080`.

## Seed data

The test data is entered through the application's own save endpoints:

- 4 specializations (Cardiology, Pediatrics, Dermatology, Neurology). Nobody holds Neurology.
- 3 offices (101, 102, 103). Office 103 has no doctor.
- 3 doctors. One holds two specializations, one has no office.
- 5 patients. Two share the last name Uwase.
- 10 appointments across October and November 2026, using all four main statuses. One patient has 4 appointments, and one doctor has two appointments on the same date.

Because of the A4 rule, when two appointments share the same doctor and date, the `CANCELLED` one must be saved first.

## Testing

All endpoints are tested in Postman. The exported collection is `clinic-quiz.postman_collection.json` at the root of the repository. Run the seed folder once on an empty database, then the query folders. The requests that modify data (C4 and the bonus delete) should be run last.

## What I practiced

- Writing derived queries and knowing when a method name is enough
- Writing JPQL against entities and fields (not tables and columns)
- Joining through collections and single-valued relations
- Aggregating with `GROUP BY` / `HAVING` and selecting an entity from a grouped query
- Running bulk `UPDATE` / `DELETE` queries with `@Modifying` and `@Transactional`
- Handling HTTP status codes (`409`, `404`) from the service layer's messages
- Avoiding infinite JSON recursion on bidirectional relations

## Author

Lendzondzo Klein Christ: Computer Science student, AUCA, Kigali.
GitHub: [klein-lkc](https://github.com/klein-lkc)
