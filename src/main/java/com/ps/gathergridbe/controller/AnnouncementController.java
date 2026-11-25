package com.ps.gathergridbe.controller;

import com.ps.gathergridbe.dto.AnnouncementCreateRequest;
import com.ps.gathergridbe.dto.AnnouncementResponse;
import com.ps.gathergridbe.service.AnnouncementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
    public AnnouncementResponse createAnnouncement(
            @Valid @RequestBody AnnouncementCreateRequest request) {
        return announcementService.createAnnouncement(request);
    }

    @PatchMapping("/{announcementId}")
    public AnnouncementResponse editAnnouncement(
            @PathVariable UUID announcementId,
            @Valid @RequestBody AnnouncementCreateRequest request) {
        return announcementService.editAnnouncement(announcementId, request);
    }

    @DeleteMapping("/{announcementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAnnouncement(
            @PathVariable UUID announcementId) {
        announcementService.deleteAnnouncement(announcementId);
    }
}