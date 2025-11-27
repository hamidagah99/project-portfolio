package de.ateam.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
public class Workshop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private LocalDate date;
    private String category;
    private String format; // Online, Präsenz, etc.
    @Enumerated(EnumType.STRING)
    private WorkshopStatus status = WorkshopStatus.DRAFT;

    // Empty constructor required by JPA
    public Workshop() {}

    public Workshop(String title, LocalDate date, String category, String format) {
        this.title = title;
        this.date = date;
        this.category = category;
        this.format = format;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    public WorkshopStatus getStatus() { return status; }
    public void setStatus(WorkshopStatus status) { this.status = status; }
}