package com.ps.gathergridbe.controller;

import com.ps.gathergridbe.dto.TicketResponse;
import com.ps.gathergridbe.service.TicketService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/{ticketNo}")
    public TicketResponse getTicketByNumber(
            @PathVariable String ticketNo) {
       return ticketService.getTicketByNumber(ticketNo);
    }

    @GetMapping("/booking/{bookingId}")
    public TicketResponse getTicketByBookingId(
            @PathVariable UUID bookingId) {
        return ticketService.getTicketByBookingId(bookingId);
    }
}