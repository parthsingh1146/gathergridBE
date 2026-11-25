package com.ps.gathergridbe.entity;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String ticketNo;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Ticket() {}

    public Ticket(String ticketNo, Booking booking) {
        this.ticketNo = ticketNo;
        this.booking = booking;
    }

    public UUID getId() {
        return id;
    }

    public String getTicketNo() {
        return ticketNo;
    }

    public Booking getBooking() {
        return booking;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}