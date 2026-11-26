package com.ps.gathergridbe.controller;

import com.ps.gathergridbe.dto.AnnouncementCreateRequest;
import com.ps.gathergridbe.dto.AnnouncementResponse;
import com.ps.gathergridbe.entity.User;
import com.ps.gathergridbe.service.AnnouncementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping("/event/{eventId}")
    public List<AnnouncementResponse> allAnnouncements(
            @PathVariable UUID eventId) {
        return announcementService.allAnnouncements(eventId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public AnnouncementResponse createAnnouncement(
            @Valid @RequestBody AnnouncementCreateRequest request , @AuthenticationPrincipal User currentUser) {
        return announcementService.createAnnouncement(request , currentUser);
    }

    @PatchMapping("/{announcementId}")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public AnnouncementResponse editAnnouncement(
            @PathVariable UUID announcementId,
            @Valid @RequestBody AnnouncementCreateRequest request , @AuthenticationPrincipal User currentUser) {
        return announcementService.editAnnouncement(announcementId, request , currentUser);
    }

    @DeleteMapping("/{announcementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public void deleteAnnouncement(
            @PathVariable UUID announcementId , @AuthenticationPrincipal User currentUser) {
        announcementService.deleteAnnouncement(announcementId , currentUser);
    }
}