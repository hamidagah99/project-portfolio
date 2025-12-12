package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.Participant;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.WorkshopStatus;
import de.ateam.veranstaltungsmanagement.data.repository.ParticipantRepository;
import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import de.ateam.veranstaltungsmanagement.data.repository.WorkshopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class WorkshopService {

    private final WorkshopRepository workshopRepository;
    private final UserRepository userRepository;
    private final ParticipantRepository participantRepository;

    public WorkshopService(WorkshopRepository workshopRepository, UserRepository userRepository, ParticipantRepository participantRepository) {
        this.workshopRepository = workshopRepository;
        this.userRepository = userRepository;
        this.participantRepository = participantRepository;
    }

    public List<Workshop> findAllWorkshops() {
        return workshopRepository.findAll();
    }

    public void saveWorkshop(Workshop workshop) {
        workshopRepository.save(workshop);
    }

    public void deleteWorkshop(Workshop workshop) {
        workshopRepository.delete(workshop);
    }

    public Workshop getByUuid(UUID uuid) {
        return workshopRepository.findById(uuid).orElseThrow();
    }

    @Transactional
    public void addParticipant(UUID workshopUuid, User user) {
        Workshop ws = getByUuid(workshopUuid);
        Participant participant;
        if (user.getParticipant() == null) {
            participant = new Participant();
            participant.setUser(user);
            participant = participantRepository.save(participant);
        } else {
            participant = participantRepository.findByUuid(user.getParticipant().getUuid());
        }
        ws.addParticipant(participant);
        workshopRepository.save(ws);
    }

    @Transactional
    public void removeParticipant(UUID workshopUuid, Participant participant) {
        Workshop ws = getByUuid(workshopUuid);
        User user = userRepository.findById(participant.getUser().getUuid()).orElseThrow();
        ws.removeParticipant(user.getParticipant());
        workshopRepository.save(ws);
    }

    public void publish(Workshop workshop) { /* leer */ }

    public void unpublish(Workshop workshop) { /* leer */ }

    public Workshop duplicate(Workshop workshop) { return workshop; }

    public List<Workshop> searchWorkshopsByStatus(String searchTerm, WorkshopStatus status) {
        return List.of();
    }

    public List<Workshop> searchWorkshops(String searchTerm) {
        return List.of();
    }

    public List<Workshop> findByStatus(WorkshopStatus status) {
        return List.of();
    }


    // 4. Publish a workshop
    public boolean publishWorkshop(UUID uuid) {
        return workshopRepository.findById(uuid).map(workshop -> {
            workshop.setStatus(WorkshopStatus.PUBLISHED);
            workshopRepository.save(workshop);
            return true;
        }).orElse(false);
    }

    // 5. Withdraw/Cancel a workshop
    public boolean cancelWorkshop(UUID uuid) {
        return workshopRepository.findById(uuid).map(workshop -> {
            workshop.setStatus(WorkshopStatus.CANCELLED);
            workshopRepository.save(workshop);
            return true;
        }).orElse(false);
    }


    public List<Workshop> findAll() {
        return workshopRepository.findAll();
    }

    public long countByStatus(WorkshopStatus status) {
        return 0;
    }

    public void delete(Workshop workshop) {
        workshopRepository.delete(workshop);
    }

    public boolean existsByLocationAndDate(String location, java.time.LocalDate date) {
        return false;
    }

    public boolean hasConflictingWorkshop(Workshop workshop) {
        return false; // Dummy-Implementierung
    }

    public Workshop WorkshopWithParticipants(UUID workshopUuid) {
        return workshopRepository.getByUuidWithParticipants(workshopUuid);
    }
}
