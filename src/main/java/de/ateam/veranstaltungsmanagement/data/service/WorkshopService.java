package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.repository.WorkshopRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkshopService {

    private final WorkshopRepository repository;

    // We ask Spring to give us the Repository automatically
    public WorkshopService(WorkshopRepository repository) {
        this.repository = repository;
    }

    // 1. Get all workshops
    public List<Workshop> findAllWorkshops() {
        return repository.findAll();
    }

    // 2. Save a workshop
    public void saveWorkshop(Workshop workshop) {
        repository.save(workshop);
    }

    // 3. Delete a workshop
    public void deleteWorkshop(Workshop workshop) {
        repository.delete(workshop);
    }
}