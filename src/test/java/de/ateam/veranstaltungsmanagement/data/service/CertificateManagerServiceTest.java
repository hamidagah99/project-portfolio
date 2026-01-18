package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.CertificateManager;
import de.ateam.veranstaltungsmanagement.data.repository.CertificateManagerRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CertificateManagerServiceTest {

    @Mock
    private CertificateManagerRepository certificateManagerRepository;

    @InjectMocks
    private CertificateManagerService certificateManagerService;

    @Test
    public void testFindAll() {
        CertificateManager manager = new CertificateManager();
        when(certificateManagerRepository.findAll()).thenReturn(List.of(manager));

        List<CertificateManager> result = certificateManagerService.findAll();

        Assertions.assertEquals(1, result.size());
        verify(certificateManagerRepository).findAll();
    }
}