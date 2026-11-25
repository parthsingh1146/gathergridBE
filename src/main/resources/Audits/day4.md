GatherGrid --- Day 4 Audit
Project: GatherGrid
Backend stack: Java 21, Spring Boot 4.x, Maven, PostgreSQL, Spring
Data JPA
Audit basis: Progress and code shared in the Day 4 conversation.
This is a conversation-based audit, not a fresh inspection of the
repository.
1. Day 4 Summary
   The core backend structure is taking shape. User, Event, Booking, and
   Ticket have initial entity/repository/service/controller work. Booking
   validation now checks event approval, event timing, duplicate active
   bookings, and seat capacity.

Current assessment: Core backend implementation is in progress. Do
not mark the backend production-ready until the remaining modules,
ticket integration, security, concurrency handling, and integration
tests are completed.
2. Module Status
   Module                  Current status          Notes
   User                    Basic implementation    Registration, user
   lookup, email
   lookup/existence, DTO
   mapping, password
   encoder setup discussed

Event                   Basic implementation    Create and
read/search/filter
endpoints discussed;
organizer ID is
temporarily supplied by
request

Booking                 Basic implementation    Create, list by user,
cancel; validation and
capacity count added

Ticket                  Basic implementation    Generate and fetch
ticket by ticket number
or booking ID; must
integrate with booking
flow

Announcement            Pending                 Next planned module
EventResource           Pending                 Next planned module
3. Booking Flow Audit
   Implemented in the shared code
- Fetches the user and event, returning not-found errors when missing.
- Requires the event status to be APPROVED.
- Rejects booking if the event has already started or ended.
- Prevents a second active BOOKED booking for the same user and
  event.
- Counts bookings with BOOKED status and rejects when the count
  reaches totalSeats.
- Allows a previously cancelled booking to be booked again, because
  the duplicate check only considers BOOKED.
- Checks booking ownership during cancellation.
- Rejects cancellation after the event has started.
- Updates booking status to CANCELLED.
  Still to address
- Concurrency: The seat-count check can race when multiple
  requests try to reserve the last seat. Add database-level
  locking/coordination during integration.
- Cancellation state: Ensure only BOOKED bookings can be
  cancelled; return a conflict-style error for already-cancelled
  bookings.
- Error semantics: Use suitable HTTP mappings for validation
  errors, conflicts, and access-denied cases. EntityExistsException
  should not be used as a generic ownership error.
- Security: Do not trust userId supplied in query parameters or
  paths once authentication is added. Derive the user identity from
  the authenticated principal and enforce ownership.
- Tests: Test capacity, duplicate booking, cancellation,
  rebooking, and simultaneous booking requests.
4. Ticket Flow Audit
   Implemented in the shared code
- Fetches the booking by ID.
- Requires booking status BOOKED.
- Generates a ticket number using a UUID-based value.
- Saves a ticket and maps it to TicketResponse.
- Supports ticket lookup by ticket number and booking ID.
- Controller exposes read endpoints for both lookup paths.
  Still to address
- Check whether a ticket already exists for a booking before creating
  another.
- Keep the database unique constraint on Ticket.booking /
  booking_id; application checks alone cannot prevent every
  concurrent duplicate.
- Integrate ticket creation into successful booking creation so
  booking and ticket persistence share a transaction.
- Do not expose a public ticket-generation endpoint.
- Authorize ticket reads so one user cannot access another user's
  ticket.
5. Repository and DTO Notes
- Confirm BookingRepository declares:
  long countByEventIdAndStatus(UUID eventId, BookingStatus status);
- Existing repository methods discussed include booking lookup by
  user/event/status and ticket lookup by ticket number/booking ID.
- Keep password hashes out of response DTOs.
- Public registration must not accept a role from the client; new
  users should default to STUDENT.
- BigDecimal is appropriate for event prices.
- availableSeats is derived as
  totalSeats - count(BOOKED bookings); it is not stored as a
  separate Event field.
6. Remaining Core Backend Work
1. Implement Announcement DTOs, service, and controller.
2. Implement EventResource DTOs, service, and controller.
3. Integrate ticket generation into booking creation.
4. Add authentication and authorization with Spring Security.
5. Add database locking/coordination for capacity and enforce duplicate
   constraints.
6. Improve consistent exception-to-HTTP status mapping.
7. Run integration tests across the complete booking lifecycle.
7. Definition of Core Backend Complete
   The core backend can be considered functionally complete only after: -
   Announcement and EventResource APIs work. - A user can register and
   retrieve approved events. - A user can book an available event and
   receive exactly one ticket. - Duplicate active bookings and
   over-capacity bookings are rejected, including concurrent attempts. -
   Cancellation and rebooking follow the defined rules. - Users cannot read
   or modify another user's protected resources. - Integration tests verify
   success and failure cases.
8. Day 4 Verdict
   Progress: The main structure and initial business logic are in
   place.
   Not yet complete: Announcement, EventResource, ticket-booking
   integration, security, locking, and end-to-end verification.

Treat this as a working development checkpoint, not a
production-readiness sign-off.