package de.ateam.service;

import de.ateam.entity.Workshop;
import de.ateam.repository.WorkshopRepository;
import org.springframework.stereotype.Service;

import java.util.List;

import de.ateam.entity.WorkshopStatus;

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

    // 4. Publish a workshop
    public boolean publishWorkshop(Long id) {
        return repository.findById(id).map(workshop -> {
            workshop.setStatus(WorkshopStatus.PUBLISHED);
            repository.save(workshop);
            return true;
        }).orElse(false);
    }

    // 5. Withdraw/Cancel a workshop
    public boolean cancelWorkshop(Long id) {
        return repository.findById(id).map(workshop -> {
            workshop.setStatus(WorkshopStatus.CANCELLED);
            repository.save(workshop);
            return true;
        }).orElse(false);
    }

}