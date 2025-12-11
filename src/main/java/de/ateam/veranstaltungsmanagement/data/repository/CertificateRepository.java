package de.ateam.veranstaltungsmanagement.data.repository;


import de.ateam.veranstaltungsmanagement.data.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CertificateRepository extends JpaRepository<Certificate, UUID> {
}
