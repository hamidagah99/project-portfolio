package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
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

    public WorkshopService(WorkshopRepository workshopRepository, UserRepository userRepository) {
        this.workshopRepository = workshopRepository;
        this.userRepository = userRepository;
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

    public Workshop getById(UUID uuid) {
        return workshopRepository.findById(uuid).orElseThrow();
    }

    @Transactional
    public void addParticipant(UUID workshopUuid, UUID userUuid) {
        Workshop ws = getById(workshopUuid);
        User user = userRepository.findById(userUuid).orElseThrow();
        ws.addParticipant(user);
        workshopRepository.save(ws);
    }

    @Transactional
    public void removeParticipant(UUID workshopUuid, UUID userUuid) {
        Workshop ws = getById(workshopUuid);
        User user = userRepository.findById(userUuid).orElseThrow();
        ws.removeParticipant(user);
        workshopRepository.save(ws);
    }
}