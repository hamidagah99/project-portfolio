package de.ateam.veranstaltungsmanagement.data.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import de.ateam.veranstaltungsmanagement.data.enums.Affiliation;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import jakarta.persistence.*;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "app_user")
public class User {

    @Id
    private UUID uuid;

    private String title;
    private String firstName;
    private String lastName;

    private String email;
    private String phone;

    private Affiliation affiliation;
    private String company;

    private String argon2hash;

    private boolean admin;

    @OneToOne(mappedBy = "user")
    private Participant participant;

    @OneToOne(mappedBy = "user")
    private Trainer trainer;

    @OneToOne(mappedBy = "user")
    private CertificateManager certificateManager;

    @OneToMany(mappedBy = "federfuehrung")
    private Set<Workshop> workshop;

    public User() {
        this.uuid = UuidCreator.getTimeOrderedEpoch();
    }

    public boolean checkPassword(String password) {
        Argon2PasswordEncoder arg2SpringSecurity = new Argon2PasswordEncoder(16, 32, 1, 60000, 10);
        return arg2SpringSecurity.matches(password, this.argon2hash);
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public Participant getParticipant() {
        return participant;
    }

    public void setParticipant(Participant participant) {
        this.participant = participant;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public boolean isAdmin() {
        return this.admin;
    }

    public Affiliation getAffiliation() {
        return affiliation;
    }

    public void setAffiliation(Affiliation affiliation) {
        this.affiliation = affiliation;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getArgon2hash() {
        return argon2hash;
    }

    public void setArgon2hash(String argon2hash) {
        this.argon2hash = argon2hash;
    }

    public void setAdmin(boolean role) {
        this.admin = role;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public Trainer getTrainer() {
        return trainer;
    }

    public void setTrainer(Trainer trainer) {
        this.trainer = trainer;
    }

    public CertificateManager getCertificateManager() {
        return certificateManager;
    }

    public void setCertificateManager(CertificateManager certificateManager) {
        this.certificateManager = certificateManager;
    }

    public Set<Workshop> getWorkshop() {
        return workshop;
    }

    public void setWorkshop(Set<Workshop> workshop) {
        this.workshop = workshop;
    }

    @Lob
    @Column(length = 1000000) // Allows up to 1MB
    private byte[] profilePicture;

    public byte[] getProfilePicture() {
        return profilePicture;
    }

    public void setProfilePicture(byte[] profilePicture) {
        this.profilePicture = profilePicture;
    }

}
