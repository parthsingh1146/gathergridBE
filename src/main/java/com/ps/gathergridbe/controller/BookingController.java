
package com.ps.gathergridbe.controller;

import com.ps.gathergridbe.dto.BookingCreateRequest;
import com.ps.gathergridbe.dto.BookingResponse;
import com.ps.gathergridbe.entity.User;
import com.ps.gathergridbe.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
            @AuthenticationPrincipal User currentUser) {
        return bookingService.createBooking(request, currentUser.getId());
    }
    @GetMapping("/me")
    public List<BookingResponse> getMyBookings(
            @AuthenticationPrincipal User currentUser) {
        return bookingService.getBookingsByUser(currentUser.getId());
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<BookingResponse> getBookingsByUser(
            @PathVariable UUID userId) {
        return bookingService.getBookingsByUser(userId);
    }

    @PatchMapping("/{bookingId}/cancel")
    public BookingResponse cancelBooking(
            @PathVariable UUID bookingId,
            @AuthenticationPrincipal User currentUser) {
        return bookingService.cancelBooking(bookingId, currentUser.getId());
    }
}

