package de.ateam.service;

import de.ateam.entity.Workshop;
import de.ateam.entity.WorkshopStatus;
import de.ateam.repository.WorkshopRepository;
import org.springframework.stereotype.Service;

import java.util.List;

import de.ateam.entity.WorkshopStatus;

@Service
public class WorkshopService {

    private final WorkshopRepository repository;

    public WorkshopService(WorkshopRepository repository) {
        this.repository = repository;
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


    public List<Workshop> findAll() {
        return repository.findAll();
    }

    public long countByStatus(WorkshopStatus status) {
        return 0;
    }

    public void delete(Workshop workshop) {
        repository.delete(workshop);
    }

    public boolean existsByLocationAndDate(String location, java.time.LocalDate date) {
        return false;
    }


    public boolean hasConflictingWorkshop(Workshop workshop) {
        return false; // Dummy-Implementierung
    }

    public void save(Workshop workshop) {
        repository.save(workshop);
    }
}
