package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.PasswordResetToken;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {
    PasswordResetToken getPasswordResetTokenByUuid(UUID uuid);

    User getUserByUuid(UUID uuid);

    PasswordResetToken getPasswordResetTokenByUser(User user);
}
