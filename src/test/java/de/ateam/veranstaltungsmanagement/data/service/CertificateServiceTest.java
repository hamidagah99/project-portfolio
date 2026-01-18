package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.Certificate;
import de.ateam.veranstaltungsmanagement.data.repository.CertificateRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CertificateServiceTest {

    @Mock
    private CertificateRepository certificateRepository;

    @InjectMocks
    private CertificateService certificateService;

    private Certificate testCertificate;

    @BeforeEach
    public void setup() {
        testCertificate = new Certificate();
         testCertificate.setTitle("Participation Award");
    }

    @Test
    public void testSearchCertificates() {
        String searchTerm = "Award";
        when(certificateRepository.searchCertificates(searchTerm)).thenReturn(List.of(testCertificate));

        List<Certificate> result = certificateService.searchCertificates(searchTerm);

        Assertions.assertEquals(1, result.size());
        verify(certificateRepository).searchCertificates(searchTerm);
    }

    @Test
    public void testFindAll() {
        when(certificateRepository.findAll()).thenReturn(List.of(testCertificate));

        List<Certificate> result = certificateService.findAll();

        Assertions.assertFalse(result.isEmpty());
        verify(certificateRepository).findAll();
    }

    @Test
    public void testSaveCertificate() {
        certificateService.saveCertificate(testCertificate);

        verify(certificateRepository, times(1)).save(testCertificate);
    }

    @Test
    public void testDeleteCertificate() {
        certificateService.deleteWorkshopType(testCertificate);

        verify(certificateRepository, times(1)).delete(testCertificate);
    }
}