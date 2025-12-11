package de.ateam.veranstaltungsmanagement.data.enums;

public enum WorkshopFormat {
    PRESENCE("Präsenz"),
    ONLINE("Online via Zoom"),
    HYBRID("Hybrid");

    private final String label;

    WorkshopFormat(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
