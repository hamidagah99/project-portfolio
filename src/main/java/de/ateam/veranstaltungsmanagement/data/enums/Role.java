package de.ateam.veranstaltungsmanagement.data.enums;

public enum Role {
    ADMIN("Admin"),
    CERTIFICATE_MANAGER("Zertifikatsmanager"),
    TRAINER("Trainer"),
    PARTICIPANT("Teilnehmer");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
