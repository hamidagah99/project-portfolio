package de.ateam.veranstaltungsmanagement.data.entity;

public enum WorkshopStatus {
    DRAFT("Entwurf"),
    PUBLISHED("Veröffentlicht"),
    ARCHIVED("Archiviert"),
    CANCELLED("Abgesagt");

    private final String displayName;

    WorkshopStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
