package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.Participant;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.ParticipantStatus;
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

    @Transactional
    public Workshop duplicateWorkshop(Workshop originalWorkshop, boolean changeName) {
        if (originalWorkshop == null) {
            return null;
        }

        // Get the fully loaded workshop
        originalWorkshop = workshopRepository.getByUuidWithTrainersAndCertificates(originalWorkshop.getUuid());

        // 1. Create a brand-new Workshop instance
        Workshop newWorkshop = new Workshop();

        // 2. Copy all relevant metadata
        if (changeName)
            newWorkshop.setTitle("KOPIE - " + originalWorkshop.getTitle());
        else
            newWorkshop.setTitle(originalWorkshop.getTitle());
        newWorkshop.setStatus(originalWorkshop.getStatus());
        newWorkshop.setDescription(originalWorkshop.getDescription());
        newWorkshop.setFormat(originalWorkshop.getFormat());
        newWorkshop.setWorkshopType(originalWorkshop.getWorkshopType());
        newWorkshop.setCategory(originalWorkshop.getCategory());
        newWorkshop.setWorkUnits(originalWorkshop.getWorkUnits());

        newWorkshop.setMinParticipants(originalWorkshop.getMinParticipants());
        newWorkshop.setMaxParticipants(originalWorkshop.getMaxParticipants());

        newWorkshop.setRegistrationLink(originalWorkshop.getRegistrationLink());
        newWorkshop.setZoomLink(originalWorkshop.getZoomLink());

        // 3. Copy collections (Trainer, Certificate, Goals)
        newWorkshop.setTrainers(originalWorkshop.getTrainers());
        newWorkshop.setCertificates(originalWorkshop.getCertificates());
        newWorkshop.setLearningGoal1(originalWorkshop.getLearningGoal1());
        newWorkshop.setLearningGoal2(originalWorkshop.getLearningGoal2());
        newWorkshop.setLearningGoal3(originalWorkshop.getLearningGoal3());

        // 4. Save the new workshop
        return workshopRepository.save(newWorkshop);
    }

    public List<Workshop> searchWorkshopsByStatus(String searchTerm, WorkshopStatus status) {
        return workshopRepository.searchWorkshopsByStatus(searchTerm, status);
    }

    public List<Workshop> searchWorkshops(String searchTerm) {
        return workshopRepository.searchWorkshops(searchTerm);
    }

    public List<Workshop> findByStatus(WorkshopStatus status) {
        return workshopRepository.findByStatus(status);
    }

    public List<Workshop> findByStatusWithTimeSlots(WorkshopStatus status) {
        return workshopRepository.findByStatusWithTimeSlots(status);
    }

    // 4. Publish a workshop
    public boolean publishWorkshop(Workshop workshop) {
        Workshop workshopWithDetails = workshopRepository.getByUuidWithTrainersAndCertificates(workshop.getUuid());

        return workshopRepository.findById(duplicateWorkshop(workshopWithDetails, false).getUuid()).map(w -> {
            w.setStatus(WorkshopStatus.PUBLISHED);
            workshopRepository.save(w);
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

    // Events suchen (PUBLISHED, ARCHIVED, CANCELLED)
    public List<Workshop> searchEventWorkshops(String searchTerm) {
        List<WorkshopStatus> eventStatuses = List.of(
                WorkshopStatus.PUBLISHED,
                WorkshopStatus.ARCHIVED,
                WorkshopStatus.CANCELLED,
                WorkshopStatus.DRAFT
        );
        return workshopRepository.searchWorkshopsByStatusList(searchTerm, eventStatuses);
    }

    public List<Workshop> findAll() {
        return workshopRepository.findAll();
    }

    public Workshop getWorkshopWithParticipants(UUID workshopUuid) {
        return workshopRepository.getByUuidWithParticipants(workshopUuid);
    }

    public Workshop getWorkshopWithTrainersAndCertificates(UUID workshopUuid) {
        return workshopRepository.getByUuidWithTrainersAndCertificates(workshopUuid);
    }

    public Workshop getWorkshopWithTrainers(UUID workshopUuid) {
        return workshopRepository.getByUuidWithTrainers(workshopUuid);
    }

    public Workshop getWorkshopWithCertificates(UUID workshopUuid) {
        return workshopRepository.getByUuidWithCertificates(workshopUuid);
    }

    public int getRegisteredParticipants(Workshop workshop) {
        return workshopRepository.getByUuidWithParticipants(workshop.getUuid()).getParticipants().stream().filter(participant -> participant.getStatus() == ParticipantStatus.REGISTERED).toList().size();
    }
}
