package de.ateam.veranstaltungsmanagement.data.repository;

import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.WorkshopFormat;
import de.ateam.veranstaltungsmanagement.data.enums.WorkshopStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import java.util.List;
import java.util.UUID;

@Repository
public interface WorkshopRepository extends JpaRepository<Workshop, UUID> {
    @Override
    @Query("SELECT DISTINCT w FROM Workshop w LEFT JOIN FETCH w.timeSlots")
    List<Workshop> findAll();

    List<Workshop> findByCategory(String category);
    List<Workshop> findByStatus(WorkshopStatus status);
    @Query(value = "SELECT u.* FROM app_user u " +
            "JOIN workshop_participants wp ON u.uuid = wp.user_uuid " +
            "WHERE wp.workshop_uuid = :workshopId", nativeQuery = true)
    List<User> findUsersByWorkshopId(@Param("workshopId") UUID workshopId);

    @Query("SELECT w FROM Workshop w WHERE " +
            "LOWER(w.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(w.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(w.category) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Workshop> searchWorkshops(@Param("searchTerm") String searchTerm);

    @Query("SELECT w FROM Workshop w WHERE w.status = :status AND " +
            "(LOWER(w.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(w.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(w.category) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<Workshop> searchWorkshopsByStatus(@Param("searchTerm") String searchTerm, @Param("status") WorkshopStatus status);

    @Query("SELECT DISTINCT w.category FROM Workshop w WHERE w.category IS NOT NULL ORDER BY w.category")
    List<String> findAllCategories();

    long countByStatus(WorkshopStatus status);

    @Query("SELECT w FROM Workshop w WHERE w.format = :format")
    List<Workshop> findByFormat(@Param("format") WorkshopFormat format);

    @Query("SELECT w FROM Workshop w WHERE w.maxParticipants IS NOT NULL AND SIZE(w.participants) >= w.maxParticipants")
    List<Workshop> findFullWorkshops();

    @Query("SELECT w FROM Workshop w LEFT JOIN FETCH w.participants WHERE w.uuid = :uuid")
    Workshop getByUuidWithParticipants(@Param("uuid") UUID uuid);

    @Query("SELECT w FROM Workshop w LEFT JOIN FETCH w.timeSlots")
    List<Workshop> findAllWithTimeSlots();
}