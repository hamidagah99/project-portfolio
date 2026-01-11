package de.ateam.veranstaltungsmanagement.data.repository;

import de.ateam.veranstaltungsmanagement.data.entity.File;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface FileRepository extends JpaRepository<File, UUID> {

}