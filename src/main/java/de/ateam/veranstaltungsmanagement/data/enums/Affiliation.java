package de.ateam.veranstaltungsmanagement.data.enums;

public enum Affiliation {
    EXTERN("Extern"),
    BUW("BUW");

    private final String label;

    Affiliation(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
