package de.ateam.veranstaltungsmanagement.data.repository;

import de.ateam.veranstaltungsmanagement.data.entity.WorkshopType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WorkshopTypeRepository extends JpaRepository<WorkshopType, UUID> {
}
