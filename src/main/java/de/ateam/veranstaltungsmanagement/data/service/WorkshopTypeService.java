package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.WorkshopType;
import de.ateam.veranstaltungsmanagement.data.repository.WorkshopTypeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkshopTypeService {
    WorkshopTypeRepository workshopTypeRepository;

    WorkshopTypeService(WorkshopTypeRepository workshopTypeRepository) {
        this.workshopTypeRepository = workshopTypeRepository;
    }

    public List<WorkshopType> searchWorkshopTypes(String searchTerm) {
        return workshopTypeRepository.searchWorkshopTypes(searchTerm);
    }

    public List<WorkshopType> findAll() {
        return workshopTypeRepository.findAll();
    }

    public void saveWorkshopType(WorkshopType workshopType) {
        workshopTypeRepository.save(workshopType);
    }

    public void deleteWorkshopType(WorkshopType workshopType) {
        workshopTypeRepository.delete(workshopType);
    }
}
