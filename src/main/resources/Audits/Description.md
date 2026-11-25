# GatherGrid

## 1. User roles

Application mein 3 roles honge.

| Role | Kaam |
| --- | --- |
| **Student/User** | Events explore karna, booking karna, simulated payment, tickets aur profile manage karna |
| **Organizer** | Events create/upload karna, bookings aur attendees manage karna |
| **Admin** | Events approve/reject karna aur platform manage karna |

Ek user ka role decide karega ki woh kaunse pages aur operations access kar sakta hai.

---

# 2. Homepage aur Event Discovery

Homepage application ka main entry point hoga.

### Homepage par kya dikhega?

- Featured events
- Upcoming events
- Trending/popular events
- Event categories
- Search bar
- City/location filter
- Date filter
- Price filter
- Free/paid filter
- Event cards with poster, title, date, venue and price
- Pagination

### Event card par example

**Jaipur Tech Summit 2026**

- Date: 15 November 2026
- Venue: Jaipur
- Price: ₹499
- Available seats
- `View Details` button

Event list backend se aayegi, hardcoded cards se nahi.

### Event detail page

Har event ke liye dedicated detail page hoga:

- Event poster
- Title and description
- Date and time
- Venue and city
- Organizer details
- Ticket price
- Total capacity / available seats
- Registration deadline
- Booking button
- Event status
- Related events

**Business rule:** Cancelled, completed ya registration deadline cross kar chuke events par new booking allow nahi hogi.

---

# 3. Authentication aur User Profile

### Authentication pages

- Register
- Login
- Logout
- Current user session
- Unauthorized access page

Authentication JWT-based hogi.

### Profile page

User apna profile dekh aur update kar sakega.

Fields:

- Full name
- Email
- Phone number, optional
- Profile image, optional
- Account creation date
- Role

Email unique hoga. Password securely hash karke store hoga.

Profile mein user ye bhi dekh sakega:

- Total bookings
- Upcoming events
- Completed events
- Cancelled bookings

Password change aur forgot-password functionality ko abhi optional rakhenge, taaki core project ka scope control mein rahe.

---

# 4. Booking aur Simulated Payment

Ye application ka central workflow hoga.

### Complete booking flow

`Homepage
   ↓
Event Details
   ↓
Book Event
   ↓
Booking Confirmation
   ↓
Digital Ticket
   ↓
My Bookings`

### Checkout page

User ko dikhaya jayega:

- Event details
- Ticket price
- Quantity
- Total amount
- Confirm payment button

---

# 5. My Bookings aur Event Status

User ke liye `My Bookings` dedicated page hoga.

Har booking ke saath:

- Event poster and title
- Event date
- Venue
- Booking ID
- Ticket ID
- Amount
- Booking status
- Payment status
- Ticket access
- Cancellation option, agar eligible ho

### Event timing ke according status

Tera idea upcoming, active aur completed wala sahi hai.

Lekin yahan ek distinction important hai: **event status aur booking status alag concepts hain.**

### Event status

| Status | Meaning |
| --- | --- |
| `DRAFT` | Organizer abhi event prepare kar raha hai |
| `PENDING_APPROVAL` | Admin approval ka wait |
| `APPROVED` | Event approved hai |
| `REJECTED` | Event reject hua |
| `CANCELLED` | Event cancel ho gaya |
| `COMPLETED` | Event khatam ho gaya |

`UPCOMING` aur `ACTIVE` ko event ke start/end time ke basis par derive kar sakte hain:

- Start time se pehle: Upcoming
- Start aur end time ke beech: Active
- End time ke baad: Completed, provided event cancelled nahi hua

Isse event ko manually `ACTIVE` update karne ki zaroorat nahi padegi.

### Booking status

| Status | Meaning |
| --- | --- |
| `PENDING` | Booking/payment process incomplete |
| `CONFIRMED` | Booking successful |
| `CANCELLED` | Booking cancel hui |
| `FAILED` | Booking flow fail hua |

Payment status independently track hoga.

### Cancellation

User booking cancel kar sakega, agar event ki cancellation policy allow karti hai.

Cancellation ke baad:

- Ticket invalid ho jayega.
- Booking history mein rahegi.
- Seat availability update hogi.
- Cancelled ticket se protected resources access nahi honge.

Booking delete nahi karenge. History preserve karenge.

---

# 6. Organizer Dashboard: Event Upload aur Management

Organizer ke liye separate dashboard hoga.

### Organizer kya kar sakega?

- New event create karna
- Poster upload ya image URL provide karna
- Event details edit karna
- Draft save karna
- Event approval ke liye submit karna
- Approval/rejection status dekhna
- Rejection reason dekhna
- Eligible event cancel karna
- Attendee list dekhna
- Confirmed bookings count dekhna
- Booking statistics dekhna

### Event form

`Title
Description
Category
Poster
Venue
City
Start Date & Time
End Date & Time
Registration Deadline
Ticket Price
Total Capacity`

Validation rules:

- End time, start time ke baad hona chahiye.
- Registration deadline event start hone se pehle honi chahiye.
- Capacity positive honi chahiye.
- Price negative nahi ho sakti.
- Approved event ko edit karne par reapproval ki zaroorat ho sakti hai.
- Organizer sirf apne events modify kar sakega.

### Event moderation flow

`Organizer creates event
         ↓
       DRAFT
         ↓
  Submit for approval
         ↓
PENDING_APPROVAL
         ↓
      Admin
       ↙  ↘
  APPROVED  REJECTED`

Admin approval ke bina event public booking ke liye available nahi hoga.

---

# 7. Admin Dashboard

Admin platform ke events moderate kar sakega.

Features:

- Pending events
- Approve/reject event
- Rejection reason
- All events list
- Cancelled events
- Basic user list
- Event and booking statistics
- Platform announcements

Admin actions backend par protected honge. Frontend par admin button hide kar dena security nahi hai.

---

# 8. Digital Tickets

Successful booking ke baad user ko digital ticket milega.

Ticket page par:

- Unique ticket identifier
- Event name
- Date and venue
- Attendee name
- Booking reference
- Ticket status

Optional stretch feature:

- QR code
- Downloadable ticket PDF

Ticket identifier unpredictable hona chahiye aur backend par booking authorization check honi chahiye.

Phase 1 mein ticket verification ke liye QR scanner banana zaroori nahi. Pehle ticket generate aur validate karna implement karenge.

---

# 9. Announcements aur Event Resources

Ye features pehle roadmap mein bhi the, toh inhe scope mein rakhenge.

### Announcements

Organizer event ke liye announcement publish kar sakega.

Examples:

- Venue change
- Event schedule update
- Important instructions
- Event cancellation

Students relevant event announcements dekh sakenge.

### Event resources

Organizer event ke saath resources attach kar sakega:

- PDF schedule
- Workshop notes
- Event instructions
- Preparation material

Protected resources ke liye booking authorization check hogi.

**Optional:** PDF upload/download core feature rahega; PDF text extraction ko baad mein add kar sakte hain.

---

# 10. Complete navigation structure

Ab frontend ko user ke perspective se organize karte hain.

### Public pages

`/
├── Home
├── Explore Events
├── Event Details
├── Login
└── Register`

### Student pages

`/student
├── Dashboard
├── Profile
├── My Bookings
├── Booking Details
├── My Tickets
├── Announcements
└── Event Resources`

### Organizer pages

`/organizer
├── Dashboard
├── My Events
├── Create Event
├── Edit Event
├── Event Bookings
├── Attendees
├── Announcements
└── Resources`

### Admin pages

`/admin
├── Dashboard
├── Pending Events
├── All Events
├── Event Moderation
├── Users
└── Announcements`

---