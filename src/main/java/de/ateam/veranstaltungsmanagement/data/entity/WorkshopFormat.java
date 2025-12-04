package de.ateam.veranstaltungsmanagement.data.entity;

public enum WorkshopFormat {
    PRESENCE("Präsenz"),
    ONLINE("Online via Zoom"),
    HYBRID("Hybrid");

    private final String displayName;

    WorkshopFormat(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static WorkshopFormat fromString(String format) {
        if (format == null) return PRESENCE;
        return switch (format.toLowerCase()) {
            case "online", "zoom" -> ONLINE;
            case "hybrid" -> HYBRID;
            default -> PRESENCE;
        };
    }
}
