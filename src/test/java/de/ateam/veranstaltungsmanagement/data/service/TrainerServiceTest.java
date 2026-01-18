package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.Trainer;
import de.ateam.veranstaltungsmanagement.data.repository.TrainerRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TrainerServiceTest {

    @Mock
    private TrainerRepository trainerRepository;

    @InjectMocks
    private TrainerService trainerService;

    @Test
    public void testFindAll() {
        // Arrange
        Trainer trainer = new Trainer();
        when(trainerRepository.findAll()).thenReturn(List.of(trainer));

        // Act
        List<Trainer> result = trainerService.findAll();

        // Assert
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals(1, result.size());
        verify(trainerRepository).findAll();
    }
}