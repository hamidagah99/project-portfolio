package de.ateam.veranstaltungsmanagement.data.enums;

public enum WorkshopStatus {
    PRESET("Vorlage", "waiting"),
    DRAFT("Entwurf", "contrast"),
    PUBLISHED("Aktiv", "success"),
    ARCHIVED("Archiviert", "error"),
    CANCELLED("Abgesagt", "contrast");

    private final String label;
    private final String color;

    WorkshopStatus(String label, String color) {
        this.label = label;
        this.color = color;
    }

    public String getLabel() {
        return label;
    }

    public String getColor() {
        return color;
    }
}