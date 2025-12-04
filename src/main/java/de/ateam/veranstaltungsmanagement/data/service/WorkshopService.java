package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.entity.WorkshopStatus;
import de.ateam.veranstaltungsmanagement.data.repository.WorkshopRepository;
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

    public List<Workshop> findAll() {
        return List.of();
    }

    public long countByStatus(WorkshopStatus status) {
        return 0;
    }

    public void delete(Workshop workshop) { /* leer */ }

    public boolean existsByLocationAndDate(String location, java.time.LocalDate date) {
        return false;
    }


    public boolean hasConflictingWorkshop(Workshop workshop) {
        return false; // Dummy-Implementierung
    }

    public void save(Workshop workshop) {
        // Dummy-Implementierung
    }
}
