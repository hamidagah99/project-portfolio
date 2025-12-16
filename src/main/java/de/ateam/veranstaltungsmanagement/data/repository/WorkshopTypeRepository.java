package de.ateam.veranstaltungsmanagement.data.repository;

import de.ateam.veranstaltungsmanagement.data.entity.WorkshopType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface WorkshopTypeRepository extends JpaRepository<WorkshopType, UUID> {
    @Query("SELECT w FROM WorkshopType w WHERE " +
            "LOWER(w.title) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<WorkshopType> searchWorkshopTypes(@Param("searchTerm") String searchTerm);
}
