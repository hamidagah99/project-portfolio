package de.ateam.veranstaltungsmanagement.data.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import de.ateam.veranstaltungsmanagement.data.enums.WorkshopFormat;
import de.ateam.veranstaltungsmanagement.data.enums.WorkshopStatus;
import jakarta.persistence.*;

import java.util.Set;
import java.util.UUID;

@Entity
public class Workshop {

    @Id
    private UUID uuid;
    private String title;
    private String description;
    private WorkshopFormat format;

    private String category;
    private int workUnits;

    @ManyToMany
    private Set<Trainer> trainers;

    private String registrationLink;
    private String zoomLink;

    @ManyToOne
    private File image;

    @ManyToMany
    private Set<Participant> participants;

    private int maxParticipants;
    private int minParticipants;

    @OneToMany(mappedBy = "workshop" )
    private Set<TimeSlot> timeSlots;

    @ManyToMany
    private Set<Certificate> certificates;

    @ManyToMany
    private Set<LearningGoal> learningGoals;

    @ManyToOne
    private WorkshopType workshopType;

    @ManyToOne
    private User federfuehrung;

    private WorkshopStatus status;

    public Workshop() {
        this.uuid = UuidCreator.getTimeOrderedEpoch();
        this.status = WorkshopStatus.PRESET;
    }

    public File getImage() {
        return image;
    }

    public void setImage(File image) {
        this.image = image;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public WorkshopFormat getFormat() {
        return format;
    }

    public void setFormat(WorkshopFormat formatEnum) {
        this.format = formatEnum;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(int maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public int getMinParticipants() {
        return minParticipants;
    }

    public void setMinParticipants(int minParticipants) {
        this.minParticipants = minParticipants;
    }

    public int getWorkUnits() {
        return workUnits;
    }

    public void setWorkUnits(int workUnits) {
        this.workUnits = workUnits;
    }

    public Set<Trainer> getTrainers() {
        return trainers;
    }

    public void setTrainers(Set<Trainer> trainers) {
        this.trainers = trainers;
    }

    public String getRegistrationLink() {
        return registrationLink;
    }

    public void setRegistrationLink(String registrationLink) {
        this.registrationLink = registrationLink;
    }

    public Set<LearningGoal> getLearningGoals() {
        return learningGoals;
    }

    public void setLearningGoals(Set<LearningGoal> learningGoals) {
        this.learningGoals = learningGoals;
    }

    public WorkshopStatus getStatus() {
        return status;
    }

    public void setStatus(WorkshopStatus status) {
        this.status = status;
    }

    public void addParticipant(Participant participant) {
        this.participants.add(participant);
    }

    public void removeParticipant(Participant participant) {
        this.participants.remove(participant);
    }

    public Set<Participant> getParticipants() {
        return participants;
    }

    public void setParticipants(Set<Participant> participants) {
        this.participants = participants;
    }

    public int getCurrentParticipantCount() {
        return participants.size();
    }

    public boolean isFull() {
        return getCurrentParticipantCount() >= maxParticipants;
    }

    public Set<TimeSlot> getTimeSlots() {
        return timeSlots;
    }

    public void setTimeSlots(Set<TimeSlot> timeSlots) {
        this.timeSlots = timeSlots;
    }

    public Set<Certificate> getCertificates() {
        return certificates;
    }

    public void setCertificates(Set<Certificate> certificates) {
        this.certificates = certificates;
    }

    public void addTimeSlot(TimeSlot timeSlot) {
        this.timeSlots.add(timeSlot);
    }

    public void removeTimeSlot(TimeSlot timeSlot) {
        this.timeSlots.remove(timeSlot);
    }

    public User getFederfuehrung() {
        return federfuehrung;
    }

    public void setFederfuehrung(User federfuehrung) {
        this.federfuehrung = federfuehrung;
    }

    public WorkshopType getWorkshopType() {
        return workshopType;
    }

    public void setWorkshopType(WorkshopType workshopType) {
        this.workshopType = workshopType;
    }

    public String getZoomLink() {
        return zoomLink;
    }

    public void setZoomLink(String zoomLink) {
        this.zoomLink = zoomLink;
    }
    // Inside Workshop.java

    private String learningGoal1;
    private String learningGoal2;
    private String learningGoal3;

    // Getters and Setters
    public String getLearningGoal1() {
        return learningGoal1;
    }

    public void setLearningGoal1(String learningGoal1) {
        this.learningGoal1 = learningGoal1;
    }

    public String getLearningGoal2() {
        return learningGoal2;
    }

    public void setLearningGoal2(String learningGoal2) {
        this.learningGoal2 = learningGoal2;
    }

    public String getLearningGoal3() {
        return learningGoal3;
    }

    public void setLearningGoal3(String learningGoal3) {
        this.learningGoal3 = learningGoal3;
    }
}
