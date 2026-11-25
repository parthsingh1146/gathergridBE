package com.ps.gathergridbe.entity;

import com.ps.gathergridbe.enums.ResourceType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;

import java.lang.reflect.Type;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "event_resources")
public class EventResource {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String title;

    @NotBlank
    @Size(max = 2048)
    @Column(nullable = false, length = 2048)
    private String sourceUrl;

    @ManyToOne(fetch = FetchType.LAZY , optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ResourceType resourceType;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected EventResource() {}

    public EventResource(String title, String sourceUrl,
                         Event event, ResourceType resourceType) {
        this.title = title;
        this.sourceUrl = sourceUrl;
        this.event = event;
        this.resourceType = resourceType;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public ResourceType getResourceType() {
        return resourceType;
    }

    public void setResourceType(ResourceType resourceType) {
        this.resourceType = resourceType;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
