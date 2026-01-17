package de.ateam.veranstaltungsmanagement.data.enums;

public enum ParticipantStatus {
    WAITLIST("Auf der Warteliste"),
    REGISTERED("Registriert"),
    CANCELLED("Zurückgetreten"),
    ABANDONED("Abgelehnt");

    private final String label;

    ParticipantStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
