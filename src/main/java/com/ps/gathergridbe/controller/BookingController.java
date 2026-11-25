
package com.ps.gathergridbe.controller;

import com.ps.gathergridbe.dto.BookingCreateRequest;
import com.ps.gathergridbe.dto.BookingResponse;
import com.ps.gathergridbe.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse createBooking(
            @Valid @RequestBody BookingCreateRequest request,
            @RequestParam UUID userId) {
        return bookingService.createBooking(request, userId);
    }

    @GetMapping("/user/{userId}")
    public List<BookingResponse> getBookingsByUser(
            @PathVariable UUID userId) {
        return bookingService.getBookingsByUser(userId);
    }

    @PatchMapping("/{bookingId}/cancel")
    public BookingResponse cancelBooking(
            @PathVariable UUID bookingId,
            @RequestParam UUID userId) {
        return bookingService.cancelBooking(bookingId, userId);
    }
}

