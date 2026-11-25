# GatherGrid | Day 2 Progress Audit

**Project:** GatherGrid  
**Day:** 02  
**Focus:** Repository Layer, Spring Data JPA & Database Configuration  
**Status:** Completed

## 1. Objective

Implement the repository layer for GatherGrid, understand Spring Data JPA query methods, configure the PostgreSQL connection and verify that the application runs successfully.

## 2. Work Completed

### Repository Layer

Created six repository interfaces under `com.ps.gathergridbe.repository`:

| Repository | Purpose |
|---|---|
| `UserRepository` | User data access and email lookup |
| `EventRepository` | Event data access, city and status filtering, title search |
| `BookingRepository` | User/event booking retrieval and duplicate-booking checks |
| `TicketRepository` | Ticket number and booking-based lookup |
| `AnnouncementRepository` | Retrieve announcements for an event |
| `EventResourceRepository` | Retrieve event resources and filter by resource type |

All six repositories extend `JpaRepository` with their corresponding entity and `UUID` primary-key type.

### Custom Query Methods

Practiced Spring Data JPA derived query methods, including:

- `findByEmail()`
- `existsByEmail()`
- `findByCityIgnoreCase()`
- `findByTitleContainingIgnoreCase()`
- `findByUserId()`
- `findByEventId()`
- `findByBookingId()`
- `findByEventIdAndResourceType()`

These methods allow Spring Data JPA to derive database queries from method names without manually writing SQL for each operation.

## 3. Database Configuration

Configured the application to use PostgreSQL.

```properties
spring.application.name=gathergridBE

spring.datasource.url=jdbc:postgresql://localhost:5432/gathergrid
spring.datasource.username=YOUR_POSTGRES_USERNAME
spring.datasource.password=YOUR_POSTGRES_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

**Configuration decisions:**

- PostgreSQL remains the project's database.
- The PostgreSQL JDBC driver is used.
- Removed the MySQL-specific `createDatabaseIfNotExist` option from the JDBC URL.
- Used the actual PostgreSQL credentials configured locally.
- Hibernate schema management is set to `update` for development.
- SQL logging is enabled for observing generated SQL statements.

Credentials are intentionally excluded from this audit.

## 4. Verification

| Check | Result |
|---|---|
| Java compilation using Maven | Successful |
| Application startup | Successful, as reported |
| PostgreSQL connection | Working, as reported |
| Repository interfaces | Created |
| Individual custom query tests | Not yet independently verified |
| Automated integration tests | Not yet confirmed |

## 5. Concepts Practiced

- Repository pattern and separation of concerns
- `JpaRepository<Entity, ID>` and inherited CRUD methods
- `Optional<T>` for potentially missing records
- `existsBy...` methods for existence checks
- Derived query naming conventions
- Nested entity-property queries such as `findByEventId()`
- Case-insensitive and partial-text searches
- JDBC URL and datasource configuration
- Hibernate's `ddl-auto=update` setting

## 6. Important Business Rules Still Pending

The repository layer alone does not enforce all application-level business rules. These still require appropriate service logic, database constraints and testing:

- Restrict public registration to the `STUDENT` role.
- Enforce organizer permissions.
- Prevent duplicate active bookings.
- Prevent bookings beyond event capacity.
- Validate event start and end times.
- Maintain booking and ticket consistency.
- Handle concurrent booking requests safely.

## 7. Next Steps

The next session will begin only when Day 3 is officially started.

Potential next tasks include verifying entity-to-table mappings, inspecting the generated database schema, testing repository queries and beginning the service layer according to the agreed project plan.

## Day 2 Summary

**Day 2 completed:** Six repository interfaces were created, derived query methods were practiced, Maven compilation succeeded, and the application was reported to start with a working PostgreSQL connection.

The repository layer is established. Individual query tests and automated integration tests remain separate verification tasks.
