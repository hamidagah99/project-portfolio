package de.ateam.veranstaltungsmanagement.data.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import de.ateam.veranstaltungsmanagement.data.enums.Room;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
public class TimeSlot {

    @Id
    private UUID uuid;

    private ZonedDateTime start;

    private ZonedDateTime end;

    private Room room;

    @ManyToOne
    private Workshop workshop;

    public TimeSlot() {
        this.uuid = UuidCreator.getTimeOrderedEpoch();
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public ZonedDateTime getEnd() {
        return end;
    }

    public void setEnd(ZonedDateTime end) {
        this.end = end;
    }

    public ZonedDateTime getStart() {
        return start;
    }

    public void setStart(ZonedDateTime start) {
        this.start = start;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public Workshop getWorkshop() {
        return workshop;
    }

    public void setWorkshop(Workshop workshop) {
        this.workshop = workshop;
    }
}
