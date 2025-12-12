package de.ateam.veranstaltungsmanagement.data.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;

import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;

import de.ateam.veranstaltungsmanagement.data.enums.ParticipantStatus;

@Entity
public class Participant {

    @Id
    private UUID uuid;

    @OneToOne
    private User user;

    @ManyToMany(mappedBy = "participants")
    private Set<Workshop> workshop;

    private ParticipantStatus status = ParticipantStatus.REGISTERED;

    private ZonedDateTime registeredAt = ZonedDateTime.now();

    public Participant() {
        this.uuid = UuidCreator.getTimeOrderedEpoch();
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID id) {
        this.uuid = id;
    }

    public Set<Workshop> getWorkshop() {
        return workshop;
    }

    public void setWorkshop(Set<Workshop> workshop) {
        this.workshop = workshop;
    }

    public ParticipantStatus getStatus() {
        return status;
    }

    public void setStatus(ParticipantStatus status) {
        this.status = status;
    }

    public ZonedDateTime getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(ZonedDateTime registeredAt) {
        this.registeredAt = registeredAt;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
