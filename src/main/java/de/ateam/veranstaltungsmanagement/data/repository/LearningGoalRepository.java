package de.ateam.veranstaltungsmanagement.data.repository;

import de.ateam.veranstaltungsmanagement.data.entity.LearningGoal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LearningGoalRepository extends JpaRepository<LearningGoal, UUID> {
}
