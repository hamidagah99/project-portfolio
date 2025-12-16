package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.CertificateManager;
import de.ateam.veranstaltungsmanagement.data.repository.CertificateManagerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CertificateManagerService {
    CertificateManagerRepository certificateManagerRepository;

    public CertificateManagerService(CertificateManagerRepository certificateManagerRepository) {
        this.certificateManagerRepository = certificateManagerRepository;
    }

    public List<CertificateManager> findAll() {
        return certificateManagerRepository.findAll();
    }
}
