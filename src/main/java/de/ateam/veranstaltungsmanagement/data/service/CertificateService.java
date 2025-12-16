package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.Certificate;
import de.ateam.veranstaltungsmanagement.data.repository.CertificateRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CertificateService {
    CertificateRepository certificateRepository;

    CertificateService(CertificateRepository certificateRepository) {
        this.certificateRepository = certificateRepository;
    }

    public List<Certificate> searchCertificates(String searchTerm) {
        return certificateRepository.searchCertificates(searchTerm);
    }

    public List<Certificate> findAll() {
        return certificateRepository.findAll();
    }

    public void saveCertificate(Certificate certificate) {
        certificateRepository.save(certificate);
    }

    public void deleteWorkshopType(Certificate certificate) {
        certificateRepository.delete(certificate);
    }
}
