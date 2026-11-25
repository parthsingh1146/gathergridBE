package com.ps.gathergridbe.repository;

import com.ps.gathergridbe.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TicketRepository extends JpaRepository<Ticket, UUID> {

    Optional<Ticket> findByTicketNo(String ticketNo);

    Optional<Ticket> findByBookingId(UUID bookingId);

    boolean existsByTicketNo(String ticketNo);
}
