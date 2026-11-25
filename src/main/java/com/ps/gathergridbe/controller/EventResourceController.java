
package com.ps.gathergridbe.controller;

import com.ps.gathergridbe.dto.EventResourceCreateRequest;
import com.ps.gathergridbe.dto.EventResourceResponse;
import com.ps.gathergridbe.enums.ResourceType;
import com.ps.gathergridbe.service.EventResourceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/resources")
public class EventResourceController {

    private final EventResourceService eventResourceService;

    public EventResourceController(
            EventResourceService eventResourceService) {
        this.eventResourceService = eventResourceService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventResourceResponse createResource(
            @Valid @RequestBody EventResourceCreateRequest request) {
        return eventResourceService.createResource(request);
    }

    @GetMapping("/event/{eventId}")
    public List<EventResourceResponse> getResourcesByEvent(
            @PathVariable UUID eventId) {
        return eventResourceService.getResourcesByEvent(eventId);
    }

    @GetMapping("/event/{eventId}/type/{type}")
    public List<EventResourceResponse> getResourcesByType(
            @PathVariable UUID eventId,
            @PathVariable ResourceType type) {
        return eventResourceService.getResourcesByType(eventId, type);
    }

    @PatchMapping("/{resourceId}")
    public EventResourceResponse editResource(
            @PathVariable UUID resourceId,
            @Valid @RequestBody EventResourceCreateRequest request) {
        return eventResourceService.editResource(resourceId, request);
    }

    @DeleteMapping("/{resourceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteResource(@PathVariable UUID resourceId) {
        eventResourceService.deleteResource(resourceId);
    }
}

