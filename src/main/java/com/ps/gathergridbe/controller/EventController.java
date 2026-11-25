
package com.ps.gathergridbe.controller;

import com.ps.gathergridbe.dto.EventCreateRequest;
import com.ps.gathergridbe.dto.EventResponse;
import com.ps.gathergridbe.entity.User;
import com.ps.gathergridbe.enums.EventStatus;
import com.ps.gathergridbe.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public EventResponse createEvent(
            @Valid @RequestBody EventCreateRequest request , @AuthenticationPrincipal User currentUser) {
        return eventService.createEvent(request,currentUser.getId());
    }

    @GetMapping("/{id}")
    public EventResponse getEventById(@PathVariable UUID id) {
        return eventService.getEventById(id);
    }

    @GetMapping("/city/{city}")
    public List<EventResponse> getByCity(@PathVariable String city) {
        return eventService.getEventsByCity(city);
    }

    @GetMapping("/status/{status}")
    public List<EventResponse> getByStatus(
            @PathVariable EventStatus status) {
        return eventService.getEventsByStatus(status);
    }

    @GetMapping("/search")
    public List<EventResponse> searchByTitle(
            @RequestParam String title) {
        return eventService.searchEventsByTitle(title);
    }

    @GetMapping("/organizer/{organizerId}")
    public List<EventResponse> getByOrganizer(
            @PathVariable UUID organizerId) {
        return eventService.getEventsByOrganizer(organizerId);
    }
}

