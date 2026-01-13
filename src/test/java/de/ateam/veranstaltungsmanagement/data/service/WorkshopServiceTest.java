package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.Participant;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.WorkshopStatus;
import de.ateam.veranstaltungsmanagement.data.repository.ParticipantRepository;
import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import de.ateam.veranstaltungsmanagement.data.repository.WorkshopRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WorkshopServiceTest {

    @Mock
    private WorkshopRepository workshopRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ParticipantRepository participantRepository;

    @InjectMocks
    private WorkshopService workshopService;

    private Workshop testWorkshop;

    @BeforeEach
    public void setup() {
        // dummy workshop for testing
        testWorkshop = new Workshop();
        testWorkshop.setTitle("Java Basics");
        testWorkshop.setDescription("Learn Java");
        testWorkshop.setStatus(WorkshopStatus.PUBLISHED);
        testWorkshop.setUuid(UUID.randomUUID());
        testWorkshop.setParticipants(new java.util.HashSet<>());
    }

    @Test
    public void testSaveWorkshop() {
        workshopService.saveWorkshop(testWorkshop);

        verify(workshopRepository, times(1)).save(testWorkshop);
    }

    @Test
    public void testDeleteWorkshop() {
        workshopService.deleteWorkshop(testWorkshop);
        verify(workshopRepository, times(1)).delete(testWorkshop);
    }

    @Test
    public void testDuplicateWorkshop_Logic() {

        when(workshopRepository.save(any(Workshop.class))).thenAnswer(i -> i.getArguments()[0]);


        Workshop copiedWorkshop = workshopService.duplicateWorkshop(testWorkshop);


        Assertions.assertNotNull(copiedWorkshop);

        Assertions.assertEquals("KOPIE - Java Basics", copiedWorkshop.getTitle());

        Assertions.assertEquals(WorkshopStatus.DRAFT, copiedWorkshop.getStatus());

        Assertions.assertNull(copiedWorkshop.getTimeSlots());
        Assertions.assertNull(copiedWorkshop.getParticipants());

        verify(workshopRepository, times(1)).save(any(Workshop.class));
    }

    @Test
    public void testGetByUuid() {
        UUID uuid = UUID.randomUUID();
        when(workshopRepository.findById(uuid)).thenReturn(java.util.Optional.of(testWorkshop));

        Workshop result = workshopService.getByUuid(uuid);

        Assertions.assertEquals(testWorkshop, result);
    }
    @Test
    public void testSearchWorkshopsByStatus() {
        workshopService.searchWorkshopsByStatus("Java", WorkshopStatus.PUBLISHED);

        verify(workshopRepository).searchWorkshopsByStatus("Java", WorkshopStatus.PUBLISHED);
    }

    @Test
    public void testPublishWorkshop_Success() {
        testWorkshop.setStatus(WorkshopStatus.DRAFT);
        when(workshopRepository.findById(testWorkshop.getUuid())).thenReturn(java.util.Optional.of(testWorkshop));

        boolean success = workshopService.publishWorkshop(testWorkshop.getUuid());

        Assertions.assertTrue(success);
        Assertions.assertEquals(WorkshopStatus.PUBLISHED, testWorkshop.getStatus());
        verify(workshopRepository).save(testWorkshop);
    }
    @Test
    public void testAddParticipant_CreatesNewParticipant() {
        User user = new User();
        user.setUuid(UUID.randomUUID());

        when(workshopRepository.findById(testWorkshop.getUuid())).thenReturn(java.util.Optional.of(testWorkshop));

        when(participantRepository.save(any(Participant.class))).thenAnswer(i -> i.getArguments()[0]);

        workshopService.addParticipant(testWorkshop.getUuid(), user);

        verify(participantRepository).save(any(Participant.class));
        verify(workshopRepository).save(testWorkshop);
    }

    @Test
    public void testRemoveParticipant() {
        User user = new User();
        user.setUuid(UUID.randomUUID());

        Participant participant = new Participant();
        participant.setUser(user);
        user.setParticipant(participant);

        testWorkshop.addParticipant(participant);

        when(workshopRepository.findById(testWorkshop.getUuid())).thenReturn(java.util.Optional.of(testWorkshop));
        when(userRepository.findById(user.getUuid())).thenReturn(java.util.Optional.of(user));

        workshopService.removeParticipant(testWorkshop.getUuid(), participant);

        Assertions.assertTrue(testWorkshop.getParticipants().isEmpty());
        verify(workshopRepository).save(testWorkshop);
    }



}