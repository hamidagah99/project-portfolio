package de.ateam.veranstaltungsmanagement.data.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
public class Workshop {

    @Id
    private UUID uuid;
    private String title;
    private ZonedDateTime date;
    private String category;
    private String format; // Online, Präsenz, etc.

    // Empty constructor required by JPA
    public Workshop() {}

    public Workshop(String title, ZonedDateTime date, String category, String format) {
        this.title = title;
        this.date = date;
        this.category = category;
        this.format = format;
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