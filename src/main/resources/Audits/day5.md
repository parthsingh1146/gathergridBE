GatherGrid --- Day 5 Audit
Project: GatherGrid
Backend: Java 21, Spring Boot 4.x, Maven, PostgreSQL, Spring Data
JPA
Audit basis: Code and implementation details shared in the
conversation. This is not a fresh inspection of the local repository, so
compile/runtime status is not independently verified.
1. Day 5 Summary
   The Announcement and EventResource modules now have DTO, service, and
   controller implementations drafted. The six core entity modules have
   initial implementation coverage: User, Event, Booking, Ticket,
   Announcement, and EventResource.

Assessment: Core CRUD implementation is drafted. The backend is not
yet end-to-end complete or production-ready. Security, ticket-booking
integration, concurrency protection, and final integration testing
remain.
2. Module Status
   Module                  Current status          Notes
   User                    Basic implementation    Registration, user
   lookup, email
   lookup/existence,
   response DTO, password
   encoder setup. Security
   and integration tests
   remain.

Event                   Basic implementation    Create, read,
search/filter,
organizer lookup.
Organizer ID supplied
by request is temporary
and must be replaced
with authenticated
identity.

Booking                 Basic implementation    Create, list by user,
cancel. Checks
approval, event timing,
duplicate active
booking, and capacity
count. Concurrency and
authorization remain.

Ticket                  Basic implementation    Ticket generation and
lookup by ticket
number/booking ID.
Duplicate protection
and automatic creation
during booking remain.

Announcement            Implemented draft       Create, list by event,
edit, delete. Response
mapping and setter
names should be
verified against actual
entity code.
Authorization remains.
EventResource           Implemented draft       Create, list by
event/type, edit,
delete. DTO validation,
entity
constructor/setters,
and repository methods
should be verified.
Authorization remains.
3. Announcement Module Audit
   Implemented in the shared code
- Create an announcement for an existing event.
- List announcements for an event.
- Edit announcement title and message.
- Delete an announcement.
- Map entity data to AnnouncementResponse.
  Verify
- AnnouncementResponse.from() maps all fields and does not return
  null.
- Announcement provides the required constructor and setters.
- AnnouncementCreateRequest includes validation annotations and
  suitable size limits.
- Only the event organizer or an admin can create, edit, or delete
  announcements once security is implemented.
- Consider a separate edit DTO with only title and message; the
  edit operation should not need an eventId if moving announcements
  between events is forbidden.
4. EventResource Module Audit
   Implemented in the shared code
- Create a resource attached to an existing event.
- List resources by event.
- Filter resources by event and ResourceType.
- Edit title, URL, and resource type.
- Delete a resource.
  Verify
- EventResourceCreateRequest has @NotNull, @NotBlank, and
  appropriate @Size validation.
- EventResourceResponse.from() maps fields correctly.
- The EventResource constructor argument order matches the service
  call.
- EventResourceRepository contains:
  List<EventResource> findByEventId(UUID eventId);
  List<EventResource> findByEventIdAndResourceType(UUID eventId, ResourceType resourceType);
- ResourceType values in requests match the enum exactly.
- Only the event organizer or an admin can modify resources once
  security is implemented.
- Consider a separate edit DTO without eventId, since the service
  forbids moving a resource to another event.
5. Important Backend Gaps
   Security and identity
- Configure Spring Security and authentication.
- Public registration must assign STUDENT; never trust a
  client-supplied role.
- Derive the current user from the authenticated principal rather than
  accepting arbitrary userId or organizerId query parameters.
- Restrict event, booking, ticket, announcement, and resource
  operations by role and ownership.
- Ticket lookup must not expose another user's ticket.
  Booking and ticket consistency
- Generate a ticket as part of successful booking creation in the same
  transaction.
- Prevent duplicate tickets with a database uniqueness constraint on
  Ticket.booking; an application-level existence check alone is not
  concurrency-safe.
- Add database locking/coordination around capacity checks so
  simultaneous requests cannot overbook the last seat.
- Ensure only active BOOKED bookings count toward capacity and that
  cancellation/rebooking behaves correctly.
- No payment gateway is planned; booking confirmation must not imply
  that payment was collected.
  Error handling and validation
- Finalize consistent HTTP mappings: validation errors to 400, missing
  records to 404, conflicts to 409, and authorization failures to
  403/401 as appropriate.
- Avoid using EntityExistsException for ownership/access-denied
  errors.
- Map IllegalArgumentException to a deliberate 400 response if that
  is the chosen API contract.
- Add URL and field-length validation where appropriate.
6. Final Verification Checklist
- [ ] Run .\mvnw.cmd test.
- [ ] Confirm application starts and connects to PostgreSQL.
- [ ] Exercise create/read/update/delete endpoints for all six
  modules.
- [ ] Verify invalid UUIDs, missing records, invalid request bodies,
  and invalid enum values return consistent errors.
- [ ] Test registration and confirm password hashes are never
  returned.
- [ ] Test duplicate active booking, full capacity, cancellation, and
  rebooking.
- [ ] Test simultaneous booking requests against the final available
  seat.
- [ ] Test automatic ticket generation and duplicate-ticket
  prevention.
- [ ] Test authorization for organizer/admin actions and user-owned
  bookings/tickets.
- [ ] Verify API contracts before frontend integration.
7. Day 5 Verdict
   Six core modules have implementation drafts. Announcement and
   EventResource are now covered. This means the module-building phase
   has reached its planned scope, not that the backend is finished. The
   next major phase is integration: security, booking-ticket transaction,
   concurrency safeguards, exception mapping, and end-to-end tests.