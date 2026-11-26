package com.ps.gathergridbe.controller;

import com.ps.gathergridbe.dto.EventResponse;
import com.ps.gathergridbe.dto.UserResponse;
import com.ps.gathergridbe.service.AdminService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PatchMapping("/users/{userId}/promote-organizer")
    public UserResponse promoteToOrganizer(@PathVariable UUID userId) {
        return adminService.promoteToOrganizer(userId);
    }

    @GetMapping("/events/pending")
    public List<EventResponse> getPendingEvents() {
        return adminService.getPendingEvents();
    }

    @PatchMapping("/events/{eventId}/approve")
    public EventResponse approveEvent(@PathVariable UUID eventId) {
        return adminService.approveEvent(eventId);
    }

    @PatchMapping("/events/{eventId}/reject")
    public EventResponse rejectEvent(@PathVariable UUID eventId) {
        return adminService.rejectEvent(eventId);
    }

    @PatchMapping("/events/{eventId}/cancel")
    public EventResponse cancelEvent(@PathVariable UUID eventId) {
        return adminService.cancelEvent(eventId);
    }
}