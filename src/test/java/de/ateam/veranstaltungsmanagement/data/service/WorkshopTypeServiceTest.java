package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.WorkshopType;
import de.ateam.veranstaltungsmanagement.data.repository.WorkshopTypeRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WorkshopTypeServiceTest {

    @Mock
    private WorkshopTypeRepository workshopTypeRepository;

    @InjectMocks
    private WorkshopTypeService workshopTypeService;

    private WorkshopType testType;

    @BeforeEach
    public void setup() {
        testType = new WorkshopType();
        testType.setTitle("Programming");
    }

    @Test
    public void testSearchWorkshopTypes() {
        String searchTerm = "Prog";
        when(workshopTypeRepository.searchWorkshopTypes(searchTerm)).thenReturn(List.of(testType));

        List<WorkshopType> result = workshopTypeService.searchWorkshopTypes(searchTerm);

        Assertions.assertEquals(1, result.size());
        verify(workshopTypeRepository).searchWorkshopTypes(searchTerm);
    }

    @Test
    public void testFindAll() {
        when(workshopTypeRepository.findAll()).thenReturn(List.of(testType));

        List<WorkshopType> result = workshopTypeService.findAll();

        Assertions.assertFalse(result.isEmpty());
        verify(workshopTypeRepository).findAll();
    }

    @Test
    public void testSaveWorkshopType() {
        workshopTypeService.saveWorkshopType(testType);

        verify(workshopTypeRepository, times(1)).save(testType);
    }

    @Test
    public void testDeleteWorkshopType() {
        workshopTypeService.deleteWorkshopType(testType);

        verify(workshopTypeRepository, times(1)).delete(testType);
    }
}