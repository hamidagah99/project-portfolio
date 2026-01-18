package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.TimeSlot;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.Room;
import de.ateam.veranstaltungsmanagement.data.repository.TimeSlotRepository;
import de.ateam.veranstaltungsmanagement.data.repository.WorkshopRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TimeSlotServiceTest {

    @Mock
    private TimeSlotRepository timeSlotRepository;

    @Mock
    private WorkshopRepository workshopRepository;

    @InjectMocks
    private TimeSlotService timeSlotService;

    private TimeSlot testTimeSlot;
    private Workshop testWorkshop;
    private UUID workshopUuid;
    private UUID slotUuid;

    @BeforeEach
    public void setup() {
        workshopUuid = UUID.randomUUID();
        slotUuid = UUID.randomUUID();

        testWorkshop = new Workshop();
        testWorkshop.setUuid(workshopUuid);

        testTimeSlot = new TimeSlot();
        testTimeSlot.setUuid(slotUuid);
        testTimeSlot.setWorkshop(testWorkshop);
        testTimeSlot.setStart(ZonedDateTime.now());
        testTimeSlot.setEnd(ZonedDateTime.now().plusHours(2));
        testTimeSlot.setRoom(Room.I_14_10);
    }

    @Test
    public void testGetTimeSlotsByWorkshop() {
        when(timeSlotRepository.findByWorkshopUuid(workshopUuid)).thenReturn(List.of(testTimeSlot));

        List<TimeSlot> result = timeSlotService.getTimeSlotsByWorkshop(workshopUuid);

        Assertions.assertEquals(1, result.size());
        verify(timeSlotRepository).findByWorkshopUuid(workshopUuid);
    }

    @Test
    public void testAddTimeSlot_Success() {
        when(workshopRepository.findById(workshopUuid)).thenReturn(Optional.of(testWorkshop));
        when(timeSlotRepository.save(any(TimeSlot.class))).thenAnswer(i -> i.getArguments()[0]);

        TimeSlot result = timeSlotService.addTimeSlot(workshopUuid, ZonedDateTime.now(), ZonedDateTime.now().plusHours(1), Room.I_14_10);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(testWorkshop, result.getWorkshop());
        verify(timeSlotRepository).save(any(TimeSlot.class));
    }

    @Test
    public void testUpdateTimeSlot_Success() {
        when(timeSlotRepository.findByUuid(slotUuid)).thenReturn(testTimeSlot);

        boolean result = timeSlotService.updateTimeSlot(slotUuid, ZonedDateTime.now(), ZonedDateTime.now().plusHours(3), Room.I_14_10);

        Assertions.assertTrue(result);
        verify(timeSlotRepository).save(testTimeSlot);
    }

    @Test
    public void testDeleteTimeSlot_Success() {
        when(timeSlotRepository.findByUuid(slotUuid)).thenReturn(testTimeSlot);

        boolean result = timeSlotService.deleteTimeSlot(slotUuid);

        Assertions.assertTrue(result);
        verify(timeSlotRepository).delete(testTimeSlot);
    }

    @Test
    public void testHasRoomConflict_True() {
        when(timeSlotRepository.findConflictingTimeSlots(any(), any(), any())).thenReturn(List.of(testTimeSlot));

        boolean hasConflict = timeSlotService.hasRoomConflict(Room.I_14_10, ZonedDateTime.now(), ZonedDateTime.now().plusHours(1), UUID.randomUUID());

        Assertions.assertTrue(hasConflict);
    }

    @Test
    public void testHasRoomConflict_False_IfSameSlot() {
        when(timeSlotRepository.findConflictingTimeSlots(any(), any(), any())).thenReturn(List.of(testTimeSlot));

        boolean hasConflict = timeSlotService.hasRoomConflict(Room.I_14_10, ZonedDateTime.now(), ZonedDateTime.now().plusHours(1), slotUuid);

        Assertions.assertFalse(hasConflict);
    }
}