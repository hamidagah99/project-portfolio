package de.ateam.entity;

public enum WorkshopStatus {
    DRAFT, // Der Entwurf ist dann noch nicht sichtbar für die Nutzer
    PUBLISHED, // Wird dann veröffentlicht. Ist dann sichtbar und buchbar für die Nutzer
    CANCELLED // Wird abgebrochen (siehe /F12/)
}
