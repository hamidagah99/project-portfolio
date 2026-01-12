package de.ateam.veranstaltungsmanagement.data.service;

import com.vaadin.flow.server.StreamResource;
import de.ateam.veranstaltungsmanagement.data.entity.File;
import de.ateam.veranstaltungsmanagement.data.repository.FileRepository;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.UUID;

@Service
public class FileService {
    FileRepository fileRepository;

    public StreamResource getFileStream(UUID uuid) {
        return new StreamResource("download", () -> {
            File file = fileRepository.findById(uuid)
                    .orElseThrow(() -> new RuntimeException("File not found"));
            return new ByteArrayInputStream(file.getData());
        });
    }

}
