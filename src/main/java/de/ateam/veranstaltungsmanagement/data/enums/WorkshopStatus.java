package de.ateam.veranstaltungsmanagement.data.enums;

public enum WorkshopStatus {
    DRAFT("Entwurf"),
    PUBLISHED("Veröffentlicht"),
    ARCHIVED("Archiviert"),
    CANCELLED("Abgesagt");

    private final String label;

    WorkshopStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
