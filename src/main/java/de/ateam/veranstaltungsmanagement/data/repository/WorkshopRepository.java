package de.ateam.veranstaltungsmanagement.data.repository;

import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.WorkshopFormat;
import de.ateam.veranstaltungsmanagement.data.enums.WorkshopStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface WorkshopRepository extends JpaRepository<Workshop, UUID> {

    List<Workshop> findByCategory(String category);

    List<Workshop> findByStatus(WorkshopStatus status);

    List<Workshop> findByStatusOrderByStartDateTimeDesc(WorkshopStatus status);

    List<Workshop> findByStatusOrderByDateDesc(WorkshopStatus status);


    @Query("SELECT w FROM Workshop w WHERE " +
            "LOWER(w.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(w.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(w.category) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Workshop> searchWorkshops(@Param("searchTerm") String searchTerm);

    @Query("SELECT w FROM Workshop w WHERE w.status = :status AND " +
            "(LOWER(w.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(w.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(w.category) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<Workshop> searchWorkshopsByStatus(
            @Param("searchTerm") String searchTerm,
            @Param("status") WorkshopStatus status
    );

    List<Workshop> findByStartDateTimeBetween(LocalDateTime start, LocalDateTime end);

    List<Workshop> findByDateBetween(LocalDate start, LocalDate end);

    @Query("SELECT DISTINCT w.category FROM Workshop w WHERE w.category IS NOT NULL ORDER BY w.category")
    List<String> findAllCategories();
/*
    @Query("SELECT w FROM Workshop w WHERE " +
            "(w.startDateTime >= :now OR (w.startDateTime IS NULL AND w.date >= :date)) " +
            "AND w.status = 'PUBLISHED' " +
            "ORDER BY COALESCE(w.startDateTime, CAST(CONCAT(w.date, ' 00:00:00') AS timestamp)) ASC")
    List<Workshop> findUpcomingPublishedWorkshops(
            @Param("now") LocalDateTime now,
            @Param("date") LocalDate date
    );
*/
    long countByStatus(WorkshopStatus status);


    @Query("SELECT w FROM Workshop w WHERE w.formatEnum = :format")
    List<Workshop> findByFormat(@Param("format") WorkshopFormat format);

    @Query("SELECT w FROM Workshop w WHERE w.maxParticipants IS NOT NULL " +
            "AND SIZE(w.participants) >= w.maxParticipants")
    List<Workshop> findFullWorkshops();

    @Query("SELECT w FROM Workshop w LEFT JOIN FETCH w.participants WHERE w.uuid = :uuid")
    Workshop getByUuidWithParticipants(@Param("uuid") UUID uuid);
}