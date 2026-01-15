package de.ateam.veranstaltungsmanagement.data.repository;

import de.ateam.veranstaltungsmanagement.data.entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, UUID> {

    // TimeSlot per UUID finden
    TimeSlot findByUuid(UUID uuid);

    // Alle TimeSlots eines Workshops finden
    @Query("SELECT t FROM TimeSlot t WHERE t.workshop.uuid = :workshopUuid ORDER BY t.start ASC")
    List<TimeSlot> findByWorkshopUuid(@Param("workshopUuid") UUID workshopUuid);

    // Prüfen ob Raum zu einem bestimmten Zeitpunkt belegt ist (für Konflikterkennung)
    @Query("SELECT t FROM TimeSlot t WHERE t.room = :room AND " +
            "((t.start <= :start AND t.end > :start) OR " +
            "(t.start < :end AND t.end >= :end) OR " +
            "(t.start >= :start AND t.end <= :end))")
    List<TimeSlot> findConflictingTimeSlots(
            @Param("room") de.ateam.veranstaltungsmanagement.data.enums.Room room,
            @Param("start") ZonedDateTime start,
            @Param("end") ZonedDateTime end);
}