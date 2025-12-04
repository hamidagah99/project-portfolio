package de.ateam.veranstaltungsmanagement.data.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
public class Workshop {

    @Id
    private UUID uuid;
    private String title;
    private ZonedDateTime date;
    private String description;
    private ZonedDateTime startDateTime;
    private ZonedDateTime endDateTime;

    private WorkshopFormat formatEnum;

    private String location;
    private String category;
    private int maxParticipants;
    private int minParticipants;
    private int workUnits;

    private String trainerNames;
    private String registrationLink;
    private String learningGoal1;
    private String learningGoal2;
    private String learningGoal3;

    private WorkshopStatus status;

    @OneToMany(mappedBy = "workshop", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkshopParticipant> participants = new ArrayList<>();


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
        this.title = title;
        this.date = date;
        this.category = category;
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

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ZonedDateTime getStartDateTime() { return startDateTime; }
    public void setStartDateTime(ZonedDateTime startDateTime) { this.startDateTime = startDateTime; }

    public ZonedDateTime getEndDateTime() { return endDateTime; }
    public void setEndDateTime(ZonedDateTime endDateTime) { this.endDateTime = endDateTime; }

    public WorkshopFormat getFormatEnum() { return formatEnum; }
    public void setFormatEnum(WorkshopFormat formatEnum) { this.formatEnum = formatEnum; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(int maxParticipants) { this.maxParticipants = maxParticipants; }

    public int getMinParticipants() { return minParticipants; }
    public void setMinParticipants(int minParticipants) { this.minParticipants = minParticipants; }

    public int getWorkUnits() { return workUnits; }
    public void setWorkUnits(int workUnits) { this.workUnits = workUnits; }

    public String getTrainerNames() { return trainerNames; }
    public void setTrainerNames(String trainerNames) { this.trainerNames = trainerNames; }

    public String getRegistrationLink() { return registrationLink; }
    public void setRegistrationLink(String registrationLink) { this.registrationLink = registrationLink; }

    public String getLearningGoal1() { return learningGoal1; }
    public void setLearningGoal1(String learningGoal1) { this.learningGoal1 = learningGoal1; }

    public String getLearningGoal2() { return learningGoal2; }
    public void setLearningGoal2(String learningGoal2) { this.learningGoal2 = learningGoal2; }

    public String getLearningGoal3() { return learningGoal3; }
    public void setLearningGoal3(String learningGoal3) { this.learningGoal3 = learningGoal3; }

    public WorkshopStatus getStatus() { return status; }
    public void setStatus(WorkshopStatus status) { this.status = status; }

    public List<WorkshopParticipant> getParticipants() { return participants; }

    public boolean canBePublished() { return status == WorkshopStatus.DRAFT; }

    public int getCurrentParticipantCount() { return participants.size(); }

    public boolean isFull() { return getCurrentParticipantCount() >= maxParticipants; }
}
