package de.ateam.veranstaltungsmanagement.data.enums;

public enum Room {
    M_12_08("M.12.08"),
    M_12_09("M.12.09"),
    M_12_10("M.12.10"),
    I_14_10("I.14.10");

    private final String label;

    Room(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
