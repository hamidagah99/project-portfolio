package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.TimeSlot;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.Room;
import de.ateam.veranstaltungsmanagement.data.repository.TimeSlotRepository;
import de.ateam.veranstaltungsmanagement.data.repository.WorkshopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TimeSlotService {

    private final TimeSlotRepository timeSlotRepository;
    private final WorkshopRepository workshopRepository;

    public TimeSlotService(TimeSlotRepository timeSlotRepository, WorkshopRepository workshopRepository) {
        this.timeSlotRepository = timeSlotRepository;
        this.workshopRepository = workshopRepository;
    }

    // Alle TimeSlots eines Workshops abrufen
    public List<TimeSlot> getTimeSlotsByWorkshop(UUID workshopUuid) {
        return timeSlotRepository.findByWorkshopUuid(workshopUuid);
    }

    // TimeSlot per UUID finden
    public TimeSlot findByUuid(UUID uuid) {
        return timeSlotRepository.findByUuid(uuid);
    }

    // Neuen TimeSlot hinzufügen
    @Transactional
    public TimeSlot addTimeSlot(UUID workshopUuid, ZonedDateTime start, ZonedDateTime end, Room room) {
        Workshop workshop = workshopRepository.findById(workshopUuid).orElse(null);
        if (workshop == null) {
            return null;
        }

        TimeSlot timeSlot = new TimeSlot();
        timeSlot.setWorkshop(workshop);
        timeSlot.setStart(start);
        timeSlot.setEnd(end);
        timeSlot.setRoom(room);

        return timeSlotRepository.save(timeSlot);
    }

    // TimeSlot bearbeiten
    @Transactional
    public boolean updateTimeSlot(UUID timeSlotUuid, ZonedDateTime start, ZonedDateTime end, Room room) {
        TimeSlot timeSlot = timeSlotRepository.findByUuid(timeSlotUuid);
        if (timeSlot != null) {
            timeSlot.setStart(start);
            timeSlot.setEnd(end);
            timeSlot.setRoom(room);
            timeSlotRepository.save(timeSlot);
            return true;
        }
        return false;
    }

    // TimeSlot löschen
    @Transactional
    public boolean deleteTimeSlot(UUID timeSlotUuid) {
        TimeSlot timeSlot = timeSlotRepository.findByUuid(timeSlotUuid);
        if (timeSlot != null) {
            timeSlotRepository.delete(timeSlot);
            return true;
        }
        return false;
    }

    // TimeSlot speichern (allgemein)
    public TimeSlot save(TimeSlot timeSlot) {
        return timeSlotRepository.save(timeSlot);
    }

    // Raumkonflikt prüfen
    public boolean hasRoomConflict(Room room, ZonedDateTime start, ZonedDateTime end, UUID excludeTimeSlotUuid) {
        List<TimeSlot> conflicts = timeSlotRepository.findConflictingTimeSlots(room, start, end);

        // Falls wir einen TimeSlot bearbeiten, diesen aus der Konfliktprüfung ausschließen
        if (excludeTimeSlotUuid != null) {
            conflicts = conflicts.stream()
                    .filter(t -> !t.getUuid().equals(excludeTimeSlotUuid))
                    .toList();
        }

        return !conflicts.isEmpty();
    }

    // Alle TimeSlots abrufen
    public List<TimeSlot> findAll() {
        return timeSlotRepository.findAll();
    }
}