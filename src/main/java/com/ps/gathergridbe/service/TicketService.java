package com.ps.gathergridbe.service;

import com.ps.gathergridbe.dto.TicketResponse;
import com.ps.gathergridbe.entity.Booking;
import com.ps.gathergridbe.entity.Ticket;
import com.ps.gathergridbe.entity.User;
import com.ps.gathergridbe.enums.BookingStatus;
import com.ps.gathergridbe.enums.UserRole;
import com.ps.gathergridbe.repository.BookingRepository;
import com.ps.gathergridbe.repository.TicketRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.EntityExistsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import java.util.UUID;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final BookingRepository bookingRepository;

    public TicketService(TicketRepository ticketRepository, BookingRepository bookingRepository) {
        this.ticketRepository = ticketRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public TicketResponse generateTicket(UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found"));
        if (ticketRepository.findByBookingId(bookingId).isPresent()) {
            throw new EntityExistsException("Ticket already exists for this booking");
        }
        Ticket savedTicket = createTicketForBooking(booking);
        return TicketResponse.from(savedTicket);
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicketByNumber(String ticketNo, User currentUser) {
        Ticket ticket = ticketRepository.findByTicketNo(ticketNo).orElseThrow(
                ()-> new EntityNotFoundException("Ticket not found")
        );
        validateTicketAccess(ticket,currentUser);
        return TicketResponse.from(ticket);
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicketByBookingId(UUID bookingId, User currentUser) {
        Ticket ticket = ticketRepository.findByBookingId(bookingId).orElseThrow(
                ()-> new EntityNotFoundException("Ticket not found")
        );
        validateTicketAccess(ticket, currentUser);
        return TicketResponse.from(ticket);
    }

    @Transactional
    public Ticket createTicketForBooking(Booking booking) {
        if (booking.getStatus() != BookingStatus.BOOKED) {
            throw new IllegalStateException("Cannot generate ticket for a non-active booking");
        }
        String ticketNumber = "TKT-" + UUID.randomUUID();
        Ticket ticket = new Ticket(ticketNumber, booking);
        return ticketRepository.save(ticket);
    }

    private void validateTicketAccess(Ticket ticket, User currentUser) {
        boolean isOwner = ticket.getBooking().getUser().getId().equals(currentUser.getId());
        boolean isEventOrganizer = ticket.getBooking().getEvent().getOrganizer().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == UserRole.ADMIN;

        if (!isOwner && !isEventOrganizer && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to view this ticket");
        }
    }
}
