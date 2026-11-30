# GatherGrid Backend (`gathergridBE`)

A RESTful backend for a campus event discovery, seat reservation, and ticketing platform built with **Java 21**, **Spring Boot 4**, **PostgreSQL**, and **Spring Security**.

---

## Tech Stack

* **Backend:** Java 21, Spring Boot 4 (Web MVC, Spring Data JPA, Spring Security, Validation)
* **Database:** PostgreSQL
* **Security:** Stateless JWT (`JJWT`), BCrypt Password Hashing, Role-Based Access Control (`STUDENT`, `ORGANIZER`, `ADMIN`)
* **Build Tool:** Maven

---

## Key Features

* **Concurrency-Safe Seat Booking:** Uses PostgreSQL row-level pessimistic locking (`SELECT ... FOR UPDATE`) on target events to serialize concurrent booking requests and prevent overbooking.
* **Atomic Ticket Issuance:** Validates seat availability, creates the booking, and generates a unique ticket (`TKT-<UUID>`) inside a single `@Transactional` boundary.
* **Defense-in-Depth Security:** Combines URL rules, `@PreAuthorize` role guards, `@AuthenticationPrincipal` user resolution (preventing `userId` spoofing), and service-level ownership validation.
* **Event Approval Lifecycle:** Enforces a controlled state flow (`DRAFT` → `APPROVED` / `REJECTED` / `CANCELED`) managed by admins before events accept bookings.
* **Centralized Error Handling & CORS:** Uniform JSON error responses (`400`, `401`, `403`, `404`, `409`, `500`) via `@RestControllerAdvice` and configurable CORS origins.

---

## Core API Endpoints

| Module | Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- | :--- |
| **Auth** | `POST` | `/api/auth/signup` | Public | Register a new student account |
| **Auth** | `POST` | `/api/auth/login` | Public | Authenticate and receive a JWT token |
| **Events** | `GET` | `/api/events/**` | Public | Browse and filter approved events |
| **Events** | `POST` | `/api/events` | `ORGANIZER`, `ADMIN` | Create a new event (`DRAFT`) |
| **Events** | `PATCH` / `DELETE` | `/api/events/{id}` | Owner / `ADMIN` | Update or delete an event |
| **Bookings** | `POST` | `/api/bookings` | Authenticated | Book a seat (locked) and issue ticket |
| **Bookings** | `GET` | `/api/bookings/me` | Authenticated | View current user's bookings |
| **Bookings** | `PATCH` | `/api/bookings/{id}/cancel` | Booking Owner | Cancel a booking |
| **Tickets** | `GET` | `/api/tickets/{ticketNo}` | Owner / Organizer / `ADMIN` | Fetch or verify a ticket |
| **Announcements** | `GET` / `POST` / `PATCH` / `DELETE` | `/api/announcements/**` | Public Read / Owner Write | Manage event announcements |
| **Resources** | `GET` / `POST` / `PATCH` / `DELETE` | `/api/resources/**` | Public Read / Owner Write | Manage event links and files |
| **Users** | `GET` | `/api/users/me` | Authenticated | Get logged-in user profile |
| **Admin** | `PATCH` | `/api/admin/users/{userId}/promote-organizer` | `ADMIN` | Promote a student to organizer |
| **Admin** | `GET` / `PATCH` | `/api/admin/events/**` | `ADMIN` | Review pending events (`approve` / `reject` / `cancel`) |

---

## Local Setup

1. **Clone the repository**
   ```bash
   git clone [https://github.com/parthsingh1146/gathergridBE.git](https://github.com/parthsingh1146/gathergridBE.git)
   cd gathergridBE
   ```

2. **Create a PostgreSQL database**
   ```sql
   CREATE DATABASE gathergrid;
   ```

3. **Configure environment properties**
   ```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
   ```
   Update `application.properties` with your PostgreSQL credentials, a 256-bit `jwt.secret`, and `app.cors.allowed-origins`.

4. **Run the application**
   ```bash
   ./mvnw spring-boot:run
   ```
   The server starts at `http://localhost:8080`.