package de.ateam.veranstaltungsmanagement.data.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;

import java.util.Set;
import java.util.UUID;

@Entity
public class WorkshopType {

    @Id
    private UUID uuid;

    private String title;

    @OneToMany(mappedBy = "workshopType")
    private Set<Workshop> workshop;

    public WorkshopType() {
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
