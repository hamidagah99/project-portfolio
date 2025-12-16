package de.ateam.veranstaltungsmanagement.data.repository;


import de.ateam.veranstaltungsmanagement.data.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CertificateRepository extends JpaRepository<Certificate, UUID> {
    @Query("SELECT w FROM Certificate w WHERE " +
        "LOWER(w.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
        "LOWER(w.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Certificate> searchWorkshops(@Param("searchTerm") String searchTerm);
}
