package com.ps.gathergridbe.repository;

import com.ps.gathergridbe.entity.EventResource;
import com.ps.gathergridbe.enums.ResourceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EventResourceRepository extends JpaRepository<EventResource , UUID> {
    List<EventResource> findByEventId(UUID eventId);
    List<EventResource> findByEventIdAndResourceType(UUID eventId , ResourceType resourceType);
}
