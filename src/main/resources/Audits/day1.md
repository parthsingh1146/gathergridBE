# GatherGrid
## DAY 1 Progress Report

**Project:** GatherGrid  
**Day:** 01  
**Focus:** Backend Foundation, Entities, Enums & JPA Concepts  
**Status:** Basic entity and enum implementation completed

---

### 1. Today's Objective

The objective of Day 1 was to establish the initial backend data model for GatherGrid using Java, Spring Boot, Spring Data JPA, Hibernate, and Jakarta Persistence.

The focus was on understanding how Java classes map to database tables and how relationships between entities are represented.

### 2. Entities Created

Six core entities were implemented.

| Entity | Purpose |
|---|---|
| `User` | Stores user information, credentials, and roles. |
| `Event` | Stores event details, organizer, capacity, price, location, schedule, and status. |
| `Booking` | Represents a user's booking for an event. |
| `Ticket` | Represents a ticket associated with a booking. |
| `Announcement` | Stores announcements associated with an event. |
| `EventResource` | Stores links or resources associated with an event. |

**Note:** The entity structures have been drafted. Final verification of all fields, constraints, and business rules will happen during implementation and testing.

### 3. Enums Created

The following enums are part of the current data model:

- `UserRole`: `STUDENT`, `ORGANIZER`, `ADMIN`
- `EventStatus`: `DRAFT`, `PENDING_APPROVAL`, `APPROVED`, `REJECTED`, `CANCELLED`, `COMPLETED`
- `BookingStatus`: Includes `BOOKED` and `CANCELLED`
- `ResourceType`: `PDF`, `PRESENTATION`, `LINK`, `OTHER`

Enums restrict application states to predefined values and improve consistency.

For database persistence, `@Enumerated(EnumType.STRING)` is used so that enum names are stored instead of ordinal numbers.

### 4. JPA and Hibernate Concepts Learned

The following concepts were studied using the GatherGrid entities:

**Entity Mapping**
- `@Entity`
- `@Table`
- `@Id`
- `@GeneratedValue`

**Relationships**
- `@ManyToOne`
- `@OneToOne`
- `@JoinColumn`
- `FetchType.LAZY`
- `optional = false`

**Validation and Database Constraints**
- `@NotBlank`
- `@NotNull`
- `@Size`
- `@Min`
- `@DecimalMin`
- `@Column`
- `nullable = false`
- `length`, `precision`, and `scale`

**Object Construction and Access**
- Protected no-argument constructor
- Parameterized constructor
- Getters and setters
- Private fields and encapsulation

**Timestamps and Data Types**
- `@CreationTimestamp`
- `Instant`
- `LocalDateTime`
- `UUID`
- `BigDecimal`

The main takeaway was understanding that Java-side validation, JPA mapping, and database constraints serve different purposes.

### 5. Key Design Decisions

- UUIDs are used for entity identifiers.
- `BigDecimal` is used for event prices.
- User roles are predefined using an enum.
- Bookings reference both a user and an event.
- Tickets are associated with bookings.
- Announcements and resources reference events.
- Lazy loading is used for relevant entity relationships.
- Creation timestamps are maintained for applicable entities.
- Actual payment gateway integration is outside the current scope.

### 6. Business Rules to Implement Later

The entities establish the data model, but the following rules still need implementation and testing:

- Public registration must not allow users to assign themselves privileged roles.
- Organizers must only manage events they are authorized to access.
- Event start time must precede event end time.
- Booking must respect event status, booking deadlines, and seat capacity.
- Duplicate active bookings must be prevented.
- Ticket creation must be coordinated with successful booking creation.
- Cancellation must invalidate the associated ticket.
- Database constraints and transaction handling must protect booking integrity.

These responsibilities will primarily be implemented through the service layer, repository layer, validation, and database constraints.

### 7. Current Progress

| Area | Status |
|---|---|
| Initial backend project setup | Completed |
| Core entity structures | Drafted |
| Enum structures | Drafted |
| JPA relationship concepts | Studied |
| Validation and column mapping | Studied |
| Constructors and accessors | Studied |
| Repository layer | Pending |
| Service layer | Pending |
| REST controllers | Pending |
| Security and authentication | Pending |
| Database integration testing | Pending |

### 8. Day 2 Plan

The next development session will focus on the repository layer.

Planned tasks:

1. Create `UserRepository`.
2. Extend `JpaRepository<User, UUID>`.
3. Implement email-based user lookup.
4. Implement email existence checking.
5. Create repositories for the remaining entities.
6. Understand Spring Data JPA query methods.
7. Begin connecting the entity model to database operations.

### 9. Day 1 Summary

Day 1 established the initial data model for GatherGrid and introduced the JPA concepts needed to persist and relate application data.

The next milestone is to implement repositories and begin interacting with the database. After that, development will move toward business logic in the service layer.

**End of Day 1 Report**