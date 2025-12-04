package de.ateam.veranstaltungsmanagement.data.entity;

public enum Role {
    ADMIN("Admin"),
    CERTIFICATE_MANAGER("Certificate Manager"),
    TRAINER("Trainer"),
    PARTICIPANT("Participant");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
