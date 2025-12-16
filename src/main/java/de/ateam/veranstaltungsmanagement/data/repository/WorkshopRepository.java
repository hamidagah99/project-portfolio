package de.ateam.veranstaltungsmanagement.data.repository;

import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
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
    List<Workshop> findByStatus(WorkshopStatus status);
    @Query(value = "SELECT u.* FROM app_user u " +
            "JOIN workshop_participants wp ON u.uuid = wp.user_uuid " +
            "WHERE wp.workshop_uuid = :workshopId", nativeQuery = true)
    List<User> findUsersByWorkshopId(@Param("workshopId") UUID workshopId);

    @Query("SELECT w FROM Workshop w WHERE " +
            "LOWER(w.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(w.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(w.category) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Workshop> searchWorkshops(String searchTerm);

    @Query("SELECT w FROM Workshop w WHERE w.status = :status AND " +
            "(LOWER(w.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(w.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(w.category) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<Workshop> searchWorkshopsByStatus(String searchTerm, WorkshopStatus status);

    @Query("SELECT w FROM Workshop w LEFT JOIN FETCH w.participants WHERE w.uuid = :uuid")
    Workshop getByUuidWithParticipants(@Param("uuid") UUID uuid);

    @Query("SELECT w FROM Workshop w LEFT JOIN FETCH w.timeSlots")
    List<Workshop> findAllWithTimeSlots();

    @Query("SELECT w FROM Workshop w LEFT JOIN FETCH w.trainers LEFT JOIN FETCH w.certificates WHERE w.uuid = :uuid")
    Workshop getByUuidWithTrainersAndCertificates(UUID uuid);

    @Query("SELECT w FROM Workshop w LEFT JOIN FETCH w.certificates WHERE w.uuid = :uuid")
    Workshop getByUuidWithCertificates(UUID uuid);

    @Query("SELECT w FROM Workshop w LEFT JOIN FETCH w.trainers WHERE w.uuid = :uuid")
    Workshop getByUuidWithTrainers(UUID uuid);
}