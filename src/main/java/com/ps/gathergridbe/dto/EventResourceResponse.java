package com.ps.gathergridbe.dto;

import com.ps.gathergridbe.entity.Event;
import com.ps.gathergridbe.entity.EventResource;
import com.ps.gathergridbe.enums.ResourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record EventResourceResponse(
        UUID id,
        String title,
        String sourceUrl,
        Event event,
        ResourceType resourceType,
        Instant createdAt
)
{
    public static EventResourceResponse from (EventResource eventResource){
        return new EventResourceResponse(
                eventResource.getId(), eventResource.getTitle(), eventResource.getSourceUrl(),
                eventResource.getEvent(),eventResource.getResourceType(),eventResource.getCreatedAt()
        );
    }
}
