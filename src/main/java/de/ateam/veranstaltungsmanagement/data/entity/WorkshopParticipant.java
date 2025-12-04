package de.ateam.veranstaltungsmanagement.data.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// Import der externen Enums
import de.ateam.veranstaltungsmanagement.data.entity.ParticipantStatus;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;

@Entity
@Table(name = "workshop_participants")
public class WorkshopParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "workshop_id", nullable = false)
    private Workshop workshop;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ParticipantStatus status = ParticipantStatus.REGISTERED; // ✅ hier den externen Enum nutzen

    private LocalDateTime registeredAt = LocalDateTime.now();

    public WorkshopParticipant() {}

    public WorkshopParticipant(String name, String email, Workshop workshop) {
        this.name = name;
        this.email = email;
        this.workshop = workshop;
        this.status = ParticipantStatus.REGISTERED;
        this.registeredAt = LocalDateTime.now();
    }

    // Getter und Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Workshop getWorkshop() { return workshop; }
    public void setWorkshop(Workshop workshop) { this.workshop = workshop; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public ParticipantStatus getStatus() { return status; }
    public void setStatus(ParticipantStatus status) { this.status = status; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
}
