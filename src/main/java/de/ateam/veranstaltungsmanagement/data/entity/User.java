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
    private String hash;
    private Role role;

    public User() {

    }

    public User(String firstName, String lastName, String email, String password, Role role) {
        this.uuid = UuidCreator.getTimeOrderedEpoch();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        Argon2PasswordEncoder arg2SpringSecurity = new Argon2PasswordEncoder(16, 32, 1, 60000, 10);
        this.hash = arg2SpringSecurity.encode(password);
        this.role = role;
    }

    public boolean checkPassword(String password) {
        Argon2PasswordEncoder arg2SpringSecurity = new Argon2PasswordEncoder(16, 32, 1, 60000, 10);
        return arg2SpringSecurity.matches(password, this.hash);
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
}
