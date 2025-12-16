package de.ateam.veranstaltungsmanagement.data.repository;

import de.ateam.veranstaltungsmanagement.data.entity.Trainer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TrainerRepository extends JpaRepository<Trainer, UUID> {
}
