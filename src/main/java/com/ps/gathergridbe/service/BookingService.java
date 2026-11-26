
package com.ps.gathergridbe.service;

import com.ps.gathergridbe.dto.BookingCreateRequest;
import com.ps.gathergridbe.dto.BookingResponse;
import com.ps.gathergridbe.entity.Booking;
import com.ps.gathergridbe.entity.Event;
import com.ps.gathergridbe.entity.User;
import com.ps.gathergridbe.enums.BookingStatus;
import com.ps.gathergridbe.enums.EventStatus;
import com.ps.gathergridbe.repository.BookingRepository;
import com.ps.gathergridbe.repository.EventRepository;
import com.ps.gathergridbe.repository.UserRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final TicketService ticketService;

    public BookingService(
            BookingRepository bookingRepository,
            EventRepository eventRepository,
            UserRepository userRepository, TicketService ticketService) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.ticketService = ticketService;
    }

    @Transactional
    public BookingResponse createBooking(
            BookingCreateRequest request, UUID userId) {
        User user = userRepository.findById(userId).orElseThrow(
                ()->new EntityNotFoundException("user not found"));

        Event event = eventRepository.findByIdWithLock(request.eventId()).orElseThrow(
                () -> new EntityNotFoundException("Event not found")
        );

        if (event.getStatus() != EventStatus.APPROVED) {
            throw new IllegalArgumentException("Event is not approved");
        }

        var now = java.time.LocalDateTime.now();

        if (!event.getStartsAt().isAfter(now)) {
            throw new IllegalArgumentException("Event has already started");
        }

        if (!event.getEndsAt().isAfter(now)) {
            throw new IllegalArgumentException("Event has already ended");
        }

        if(bookingRepository.existsByUserIdAndEventIdAndStatus(user.getId(), event.getId(), BookingStatus.BOOKED)){
            throw new EntityExistsException("You have already Booked for this Event");
        }

        long bookedSeats = bookingRepository.countByEventIdAndStatus(event.getId(),BookingStatus.BOOKED);
        if(bookedSeats >= event.getTotalSeats()){
            throw new IllegalArgumentException("Event is fully Booked");
        }
        Booking booking = new Booking(user,event);
        Booking savedBooking = bookingRepository.save(booking);
        ticketService.createTicketForBooking(savedBooking);
        return BookingResponse.from(savedBooking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByUser(UUID userId) {

        if(!userRepository.existsById(userId)){
            throw new EntityNotFoundException("User don't exits");
        }
        return bookingRepository.findByUserId(userId).stream().map(BookingResponse::from).toList();
    }

    @Transactional
    public BookingResponse cancelBooking(UUID bookingId, UUID userId) {

        Booking booking = bookingRepository.findById(bookingId).orElseThrow(
                ()-> new EntityNotFoundException("Booking not found")
        );
        if (!booking.getUser().getId().equals(userId)) {
            throw new AccessDeniedException(
                    "This booking does not belong to you");
        }
        if(booking.getStatus() == BookingStatus.CANCELLED){
            throw new EntityExistsException("Booking already Cancelled");
        }
        var now = LocalDateTime.now();
        if(!booking.getEvent().getStartsAt().isAfter(now)){
            throw new EntityExistsException("Event already started , You cannot cancel booking");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        Booking cancelledBooking = bookingRepository.save(booking);
        return BookingResponse.from(cancelledBooking);
    }
}

