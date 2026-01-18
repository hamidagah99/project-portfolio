package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.Participant;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.ParticipantStatus;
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

import java.util.*;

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
    private User testUser;

    @BeforeEach
    public void setup() {
        testUser = new User();
        testUser.setUuid(UUID.randomUUID());

        testWorkshop = new Workshop();
        testWorkshop.setUuid(UUID.randomUUID());
        testWorkshop.setTitle("Java Basics");
        testWorkshop.setStatus(WorkshopStatus.DRAFT);
        testWorkshop.setParticipants(new HashSet<>());
    }

    @Test
    public void testSaveWorkshop() {
        workshopService.saveWorkshop(testWorkshop);
        verify(workshopRepository).save(testWorkshop);
    }

    @Test
    public void testDeleteWorkshop() {
        workshopService.deleteWorkshop(testWorkshop);
        verify(workshopRepository).delete(testWorkshop);
    }

    @Test
    public void testDuplicateWorkshop_WithNameChange() {
        when(workshopRepository.getByUuidWithTrainersAndCertificates(testWorkshop.getUuid()))
                .thenReturn(testWorkshop);

        when(workshopRepository.save(any(Workshop.class))).thenAnswer(i -> i.getArguments()[0]);

        Workshop result = workshopService.duplicateWorkshop(testWorkshop, true);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("KOPIE - Java Basics", result.getTitle());
        verify(workshopRepository).save(any(Workshop.class));
    }

    @Test
    public void testDuplicateWorkshop_NoNameChange() {
        when(workshopRepository.getByUuidWithTrainersAndCertificates(testWorkshop.getUuid()))
                .thenReturn(testWorkshop);
        when(workshopRepository.save(any(Workshop.class))).thenAnswer(i -> i.getArguments()[0]);

        Workshop result = workshopService.duplicateWorkshop(testWorkshop, false);

        Assertions.assertEquals("Java Basics", result.getTitle());
    }

    @Test
    public void testPublishWorkshop() {

        when(workshopRepository.getByUuidWithTrainersAndCertificates(testWorkshop.getUuid()))
                .thenReturn(testWorkshop);

        UUID copyUuid = UUID.randomUUID();
        when(workshopRepository.save(any(Workshop.class))).thenAnswer(invocation -> {
            Workshop savedCopy = invocation.getArgument(0);
            savedCopy.setUuid(copyUuid);
            return savedCopy;
        });

        Workshop duplicateFound = new Workshop();
        duplicateFound.setUuid(copyUuid);
        duplicateFound.setStatus(WorkshopStatus.DRAFT);
        when(workshopRepository.findById(copyUuid)).thenReturn(Optional.of(duplicateFound));

        boolean success = workshopService.publishWorkshop(testWorkshop);

        Assertions.assertTrue(success);
        Assertions.assertEquals(WorkshopStatus.PUBLISHED, duplicateFound.getStatus());
        verify(workshopRepository, atLeast(2)).save(any(Workshop.class));
    }

    @Test
    public void testAddParticipant_NewParticipant() {
        when(workshopRepository.findById(testWorkshop.getUuid())).thenReturn(Optional.of(testWorkshop));

        when(participantRepository.save(any(Participant.class))).thenAnswer(i -> i.getArguments()[0]);

        workshopService.addParticipant(testWorkshop.getUuid(), testUser);

        verify(participantRepository).save(any(Participant.class));
        verify(workshopRepository).save(testWorkshop);
    }

    @Test
    public void testGetRegisteredParticipants() {
        Workshop wsWithPeople = new Workshop();
        wsWithPeople.setUuid(testWorkshop.getUuid());

        Participant p1 = new Participant(); p1.setStatus(ParticipantStatus.REGISTERED);
        Participant p2 = new Participant(); p2.setStatus(ParticipantStatus.REGISTERED);
        Participant p3 = new Participant(); p3.setStatus(ParticipantStatus.CANCELLED);

        wsWithPeople.setParticipants(Set.of(p1, p2, p3));

        when(workshopRepository.getByUuidWithParticipants(testWorkshop.getUuid())).thenReturn(wsWithPeople);

        int count = workshopService.getRegisteredParticipants(testWorkshop);

        Assertions.assertEquals(2, count);
    }

    @Test
    public void testSearchEventWorkshops() {
        workshopService.searchEventWorkshops("Test");

        verify(workshopRepository).searchWorkshopsByStatusList(eq("Test"), anyList());
    }
}