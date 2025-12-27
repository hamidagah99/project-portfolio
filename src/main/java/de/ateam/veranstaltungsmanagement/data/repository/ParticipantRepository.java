package de.ateam.veranstaltungsmanagement.data.repository;

import de.ateam.veranstaltungsmanagement.data.entity.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface ParticipantRepository extends JpaRepository<Participant, UUID> {
    Participant findByUuid(UUID uuid);

    // 🔹 Alle Teilnehmer mit User und Workshops direkt laden
    @Query("SELECT DISTINCT p FROM Participant p " +
            "LEFT JOIN FETCH p.user " +
            "LEFT JOIN FETCH p.workshop")
    List<Participant> findAllWithUserAndWorkshops();
}
