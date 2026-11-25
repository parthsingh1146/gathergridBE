package com.ps.gathergridbe.service;

import com.ps.gathergridbe.dto.TicketResponse;
import com.ps.gathergridbe.entity.Booking;
import com.ps.gathergridbe.entity.Ticket;
import com.ps.gathergridbe.enums.BookingStatus;
import com.ps.gathergridbe.repository.BookingRepository;
import com.ps.gathergridbe.repository.TicketRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.EntityExistsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
                .orElseThrow(()->new EntityNotFoundException("Booking not found"));
        if(booking.getStatus() != BookingStatus.BOOKED){
            throw new EntityExistsException("Cannot generate ticket for a non-active booking");
        }
        if (ticketRepository.findByBookingId(bookingId).isPresent()) {
            throw new EntityExistsException(
                    "Ticket already exists for this booking"
            );
        }
        String ticketNumber = "TKT-" + UUID.randomUUID();
        Ticket ticket = new Ticket(ticketNumber , booking);
        Ticket savedTicket = ticketRepository.save(ticket);
        return TicketResponse.from(savedTicket);
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicketByNumber(String ticketNo) {
        // TODO 7: Fetch ticket by ticket number
        // TODO 8: Throw EntityNotFoundException if missing
        // TODO 9: Return TicketResponse
        Ticket ticket = ticketRepository.findByTicketNo(ticketNo).orElseThrow(
                ()-> new EntityNotFoundException("Ticket not found")
        );
        return TicketResponse.from(ticket);
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicketByBookingId(UUID bookingId) {
        Ticket ticket = ticketRepository.findByBookingId(bookingId).orElseThrow(
                ()-> new EntityNotFoundException("Ticket not found")
        );
        return TicketResponse.from(ticket);
    }
}
