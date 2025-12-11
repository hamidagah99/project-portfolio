package de.ateam.veranstaltungsmanagement.data.repository;

import de.ateam.veranstaltungsmanagement.data.entity.CertificateManager;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CertificateManagerRepository extends JpaRepository<CertificateManager, UUID> {
}
