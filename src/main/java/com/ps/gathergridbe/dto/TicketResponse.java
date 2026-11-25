package com.ps.gathergridbe.dto;

import com.ps.gathergridbe.entity.Ticket;
import java.time.Instant;
import java.util.UUID;

public record TicketResponse(
        UUID ticketId,
        String ticketNo,
        UUID bookingId,
        Instant createdAt
) {
    public static TicketResponse from(Ticket ticket) {
        return new TicketResponse(ticket.getId(), ticket.getTicketNo(),
                ticket.getBooking().getId(),ticket.getCreatedAt());
    }
}
