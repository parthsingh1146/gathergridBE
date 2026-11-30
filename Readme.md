# GatherGrid Backend (`gathergridBE`)

A production-grade RESTful backend for a campus event discovery, seat reservation, and ticketing platform built with **Java 21**, **Spring Boot 4**, **PostgreSQL**, and **Spring Security**.

Engineered around stateless JWT authentication, defense-in-depth role and ownership authorization, atomic ticket issuance, and database-level pessimistic row locking (`SELECT ... FOR UPDATE`) to eliminate race conditions during concurrent ticket bookings.

---

## Core Engineering Highlights

* **Concurrency-Safe Booking Engine (`PESSIMISTIC_WRITE`):** Acquires an exclusive PostgreSQL row lock on the target `Event` record (`SELECT ... FOR UPDATE`) during seat validation to serialize concurrent booking requests for the same event and guarantee zero overbooking. Verified via a 25-thread `ExecutorService` + `CountDownLatch` integration test (`BookingConcurrencyTest`).
* **ACID Atomic Ticketing:** Wraps seat capacity validation, duplicate booking checks, `Booking` persistence, and unique `Ticket` generation (`TKT-<UUID>`) inside a single `@Transactional` boundary—preventing orphaned bookings without tickets.
* **Defense-in-Depth Security & IDOR Prevention:** Combines URL-level rules (`SecurityConfig`), method-level `@PreAuthorize` guards, `@AuthenticationPrincipal` caller resolution (preventing client-side `userId` spoofing), and service-layer `validateEventOwnership` checks.
* **Admin Governance & Lifecycle State Machine:** Enforces a strict event approval workflow (`DRAFT` → `APPROVED` / `REJECTED` / `CANCELED`) so unapproved or canceled events cannot accept reservations.
* **Centralized Error Handling & CORS:** Standardizes all failure responses (`400`, `401`, `403`, `404`, `409`, `500`) via `@RestControllerAdvice` and supports environment-driven CORS origins.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language & Runtime** | Java 21 |
| **Backend Framework** | Spring Boot 4 (Web MVC, Data JPA, Security, Validation) |
| **Database & ORM** | PostgreSQL, Hibernate ORM |
| **Authentication & Security** | Stateless JWT (`JJWT`), BCrypt Password Hashing, RBAC |
| **Build & Testing** | Maven, JUnit 5 (Multi-threaded Concurrency Integration Test), Postman |
| **Planned Client** | React + TypeScript + Vite, Tailwind CSS, TanStack Query, Axios |

---

## System Architecture

```mermaid
flowchart TB
    subgraph Users["User Layer"]
        S[Student]
        O[Organizer]
        A[Administrator]
    end

    subgraph Client["Presentation Layer (Planned)"]
        FE[React + TypeScript + Vite<br/>TanStack Query + Axios]
    end

    subgraph Backend["GatherGrid Backend - Implemented (Spring Boot 4)"]
        SEC[Spring Security Filter Chain<br/>CORS + JwtAuthFilter + RBAC]
        CTRL[REST Controllers<br/>Auth · Event · Booking · Ticket · Announcement · Resource · User · Admin]
        SVC[Service Layer<br/>Business Rules · Ownership Validation · @Transactional]
        REPO[Spring Data JPA Repositories<br/>Pessimistic Write Locking]
    end

    subgraph DB["Persistence Layer"]
        PG[(PostgreSQL Database)]
    end

    S & O & A --> FE
    FE -->|REST + Bearer JWT| SEC
    SEC --> CTRL
    CTRL --> SVC
    SVC --> REPO
    REPO -->|SELECT ... FOR UPDATE| PG
```

---

## Database Schema & Entity Relationships

```mermaid
erDiagram
    USER ||--o{ EVENT : organizes
    USER ||--o{ BOOKING : makes
    EVENT ||--o{ BOOKING : receives
    BOOKING ||--|| TICKET : generates
    EVENT ||--o{ ANNOUNCEMENT : contains
    EVENT ||--o{ EVENT_RESOURCE : provides

    USER {
        UUID id PK
        string name
        string email UK
        string password_hash
        string role
        string phone_no
        timestamp created_at
    }

    EVENT {
        UUID id PK
        UUID organizer_id FK
        string title
        string description
        int total_seats
        decimal price
        string city
        timestamp starts_at
        timestamp ends_at
        string status
    }

    BOOKING {
        UUID id PK
        UUID user_id FK
        UUID event_id FK
        string status
        timestamp booked_at
    }

    TICKET {
        UUID id PK
        UUID booking_id FK
        string ticket_no UK
        timestamp created_at
    }

    ANNOUNCEMENT {
        UUID id PK
        UUID event_id FK
        string title
        string message
        timestamp created_at
    }

    EVENT_RESOURCE {
        UUID id PK
        UUID event_id FK
        string title
        string source_url
        string resource_type
        timestamp created_at
    }
```

---

## Booking Concurrency & Transaction Flow

When multiple students attempt to book the last available seat simultaneously, PostgreSQL serializes access at the `Event` row level while keeping bookings on unrelated events completely parallel:

```mermaid
sequenceDiagram
    autonumber
    actor StudentA as Student A
    actor StudentB as Student B
    participant Ctrl as BookingController
    participant Svc as BookingService
    participant DB as PostgreSQL

    par Concurrent Requests for Last Seat
        StudentA->>Ctrl: POST /api/bookings (JWT A, eventId)
        StudentB->>Ctrl: POST /api/bookings (JWT B, eventId)
    end

    Ctrl->>Svc: createBooking(request, userA.id)
    Svc->>DB: BEGIN TRANSACTION
    Svc->>DB: SELECT * FROM events WHERE id = ? FOR UPDATE
    Note over DB: Row lock acquired by Student A's transaction

    Ctrl->>Svc: createBooking(request, userB.id)
    Svc->>DB: BEGIN TRANSACTION
    Svc->>DB: SELECT * FROM events WHERE id = ? FOR UPDATE
    Note over DB: Student B waits for row lock release

    DB-->>Svc: Locked Event row (totalSeats = 1)
    Svc->>DB: Check status == APPROVED, duplicate booking, and active seat count (0 < 1)
    Svc->>DB: INSERT INTO bookings (status = BOOKED)
    Svc->>DB: INSERT INTO tickets (ticket_no = TKT-UUID)
    Svc->>DB: COMMIT
    Svc-->>StudentA: 201 Created (BookingResponse)

    Note over DB: Lock released; Student B acquires lock
    DB-->>Svc: Locked Event row
    Svc->>DB: Count active bookings (1 >= 1 -> Sold Out)
    Svc->>DB: ROLLBACK (IllegalArgumentException)
    Svc-->>StudentB: 400 Bad Request ("Event is fully booked")
```

---

## Project Structure

```text
src/
├── main/
│   ├── java/com/ps/gathergridbe/
│   │   ├── config/          # SecurityConfig, CORS, PasswordEncoder
│   │   ├── controller/      # REST API endpoints (Auth, Admin, Event, Booking, Ticket, etc.)
│   │   ├── dto/             # Request & Response records/DTOs with Jakarta validation
│   │   ├── entity/          # JPA entities with UUID keys & relational mappings
│   │   ├── enums/           # UserRole, EventStatus, BookingStatus, ResourceType
│   │   ├── exception/       # GlobalExceptionHandler (@RestControllerAdvice)
│   │   ├── repository/      # Spring Data JPA repositories + PESSIMISTIC_WRITE queries
│   │   ├── security/        # JwtService, JwtAuthFilter, CustomUserDetailsService
│   │   └── service/         # Business logic, ownership guards, @Transactional workflows
│   └── resources/
│       └── application.properties.example
└── test/
    └── java/com/ps/gathergridbe/service/
        └── BookingConcurrencyTest.java   # 25-thread race condition integration test
```

---

## REST API Reference

### Authentication (Public)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/signup` | Public | Register a new `STUDENT` account |
| `POST` | `/api/auth/login` | Public | Authenticate credentials and receive a signed JWT |

### Events
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/events/**` | Public | Browse and filter approved events |
| `POST` | `/api/events` | `ORGANIZER`, `ADMIN` | Create a new event (initializes in `DRAFT` status) |
| `PATCH` / `DELETE` | `/api/events/{id}` | Event Owner / `ADMIN` | Update or delete an event |

### Bookings & Tickets
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/bookings` | Authenticated | Lock event row, reserve seat, and generate ticket |
| `GET` | `/api/bookings/me` | Authenticated | Fetch current user's bookings |
| `GET` | `/api/bookings/user/{userId}` | `ADMIN` | Inspect bookings for any user |
| `PATCH` | `/api/bookings/{bookingId}/cancel` | Booking Owner | Cancel a booking and release seat capacity |
| `GET` | `/api/tickets/{ticketNo}` | Owner / Event Organizer / `ADMIN` | Verify or view ticket by ticket number |
| `GET` | `/api/tickets/booking/{bookingId}` | Owner / Event Organizer / `ADMIN` | View ticket associated with a booking |

### Announcements & Event Resources
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/announcements/event/{eventId}` | Public | List announcements for an event |
| `POST` / `PATCH` / `DELETE` | `/api/announcements/**` | Event Owner / `ADMIN` | Create, edit, or delete event announcements |
| `GET` | `/api/resources/event/{eventId}` | Public | List resources attached to an event |
| `GET` | `/api/resources/event/{eventId}/type/{type}` | Public | Filter event resources by `ResourceType` |
| `POST` / `PATCH` / `DELETE` | `/api/resources/**` | Event Owner / `ADMIN` | Manage event links and documents |

### Users & Admin Governance
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/users/me` | Authenticated | Fetch authenticated user's profile |
| `GET` | `/api/users/{id}` | `ADMIN` | Lookup user profile by UUID |
| `GET` | `/api/users/email/{email}` | `ADMIN` | Lookup user profile by email |
| `PATCH` | `/api/admin/users/{userId}/promote-organizer` | `ADMIN` | Promote a `STUDENT` to `ORGANIZER` |
| `GET` | `/api/admin/events/pending` | `ADMIN` | List all events in `DRAFT` awaiting approval |
| `PATCH` | `/api/admin/events/{eventId}/approve` | `ADMIN` | Approve a `DRAFT` event (`DRAFT` → `APPROVED`) |
| `PATCH` | `/api/admin/events/{eventId}/reject` | `ADMIN` | Reject a `DRAFT` event (`DRAFT` → `REJECTED`) |
| `PATCH` | `/api/admin/events/{eventId}/cancel` | `ADMIN` | Cancel an active event (`CANCELED`) |

---

## Local Setup & Running Tests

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
   Set your PostgreSQL credentials, a 256-bit `jwt.secret`, and `app.cors.allowed-origins`.

4. **Run the multi-threaded concurrency test**
   ```bash
   ./mvnw test -Dtest=BookingConcurrencyTest
   ```

5. **Start the application**
   ```bash
   ./mvnw spring-boot:run
   ```
   The API starts on `http://localhost:8080`.