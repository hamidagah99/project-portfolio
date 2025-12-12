package de.ateam.veranstaltungsmanagement.data.enums;

public enum ParticipantStatus {
    REGISTERED("Registriert"),
    CANCELLED("Zurückgetreten"),
    WAITLIST("Auf der Warteliste");

    private final String label;

    ParticipantStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
