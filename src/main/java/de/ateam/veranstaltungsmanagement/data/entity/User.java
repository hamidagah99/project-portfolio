package de.ateam.veranstaltungsmanagement.data.entity;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

import java.util.UUID;

@Entity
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
    private Role role;

    public User() {
        this.uuid = UuidCreator.getTimeOrderedEpoch();
    }

    public User(String firstName, String lastName, String email, String password, Role role) {
        this.uuid = UuidCreator.getTimeOrderedEpoch();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.role = role;
    }

    public boolean checkPassword(String password) {
        Argon2PasswordEncoder arg2SpringSecurity = new Argon2PasswordEncoder(16, 32, 1, 60000, 10);
        return arg2SpringSecurity.matches(password, this.argon2hash);
    }

    public Role getRole() {
        return this.role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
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

    public void setRole(Role role) {
        this.role = role;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }
}
