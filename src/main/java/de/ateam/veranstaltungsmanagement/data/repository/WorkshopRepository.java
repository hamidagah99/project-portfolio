package de.ateam.veranstaltungsmanagement.data.repository;

import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WorkshopRepository extends JpaRepository<Workshop, UUID> {
}