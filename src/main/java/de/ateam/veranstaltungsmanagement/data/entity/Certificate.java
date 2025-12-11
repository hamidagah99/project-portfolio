package de.ateam.veranstaltungsmanagement.data.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.*;

import java.util.Set;
import java.util.UUID;

@Entity
public class Certificate {

    @Id
    private UUID uuid;

    private String title;
    private String description;

    @ManyToOne
    private CertificateManager certificateManager;

    @ManyToMany(mappedBy = "certificates")
    private Set<Workshop> workshop;

    public Certificate() {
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public CertificateManager getCertificateManager() {
        return certificateManager;
    }

    public void setCertificateManager(CertificateManager certificateManager) {
        this.certificateManager = certificateManager;
    }
}
