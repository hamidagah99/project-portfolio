package de.ateam.veranstaltungsmanagement.data.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
public class Workshop {

    @Id
    private UUID uuid;
    private String title;
    private ZonedDateTime date;
    private String category;
    private String format; // Online, Präsenz, etc.

    @ManyToMany
    @JoinTable(
            name = "workshop_participants",
            joinColumns = @JoinColumn(name = "workshop_uuid"),
            inverseJoinColumns = @JoinColumn(name = "user_uuid")
    )
    private Set<User> participants = new HashSet<>();

    // Empty constructor required by JPA
    public Workshop() {
        this.uuid = UuidCreator.getTimeOrderedEpoch();
    }

    public Workshop(String title, ZonedDateTime date, String category, String format) {
        this();
        this.title = title;
        this.date = date;
        this.category = category;
        this.format = format;
    }

    public boolean addParticipant(User user) {
        return this.participants.add(user);
    }

    public boolean removeParticipant(User user) {
        return this.participants.remove(user);
    }

    public Set<User> getParticipants() {
        return participants;
    }

    public void setParticipants(Set<User> participants) {
        this.participants = participants;
    }

    // Getters and Setters
    public UUID getUuid() { return uuid; }
    public void setUuid(UUID uuid) { this.uuid = uuid; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public ZonedDateTime getDate() { return date; }
    public void setDate(ZonedDateTime date) { this.date = date; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }
}