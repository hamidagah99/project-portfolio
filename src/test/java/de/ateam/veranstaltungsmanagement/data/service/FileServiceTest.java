package de.ateam.veranstaltungsmanagement.data.service;

import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.StreamResourceWriter;
import com.vaadin.flow.server.VaadinSession;
import de.ateam.veranstaltungsmanagement.data.entity.File;
import de.ateam.veranstaltungsmanagement.data.repository.FileRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FileServiceTest {

    @Mock
    private FileRepository fileRepository;

    @Mock
    private VaadinSession mockSession;

    @InjectMocks
    private FileService fileService;

    @Test
    public void testGetFileStream_Success() throws IOException {
        UUID fileUuid = UUID.randomUUID();
        File testFile = new File();
        testFile.setData(new byte[]{1, 2, 3});

        when(fileRepository.findById(fileUuid)).thenReturn(java.util.Optional.of(testFile));

        StreamResource resource = fileService.getFileStream(fileUuid);
        Assertions.assertNotNull(resource);

        StreamResourceWriter writer = resource.getWriter();

        writer.accept(new ByteArrayOutputStream(), mockSession);

        verify(fileRepository).findById(fileUuid);
    }

    @Test
    public void testGetFileStream_NotFound() {
        UUID fileUuid = UUID.randomUUID();
        when(fileRepository.findById(fileUuid)).thenReturn(java.util.Optional.empty());

        StreamResource resource = fileService.getFileStream(fileUuid);
        StreamResourceWriter writer = resource.getWriter();

        Assertions.assertThrows(RuntimeException.class, () -> {
            writer.accept(new ByteArrayOutputStream(), mockSession);
        });
    }
}