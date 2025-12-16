package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.PasswordResetToken;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.repository.PasswordResetTokenRepository;
import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.UUID;

@Service
public class    PasswordResetService {
    private final UserRepository userRepository;

    private final PasswordResetTokenRepository tokenRepository;

    private final EmailService emailService;

    private static final long EXPIRATION_HOURS = 1; // token valid for 1 hour

    public PasswordResetService(UserRepository userRepository,  PasswordResetTokenRepository tokenRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
    }

    public void createPasswordResetToken(String email) {
        User user = userRepository.getUserByEmail(email);
        if(user == null) {
            return;
        }

        PasswordResetToken passwordResetToken = tokenRepository.getPasswordResetTokenByUser(user);
        if(passwordResetToken != null) {
            tokenRepository.delete(passwordResetToken);
        }

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setExpiryDate(ZonedDateTime.now().plusHours(EXPIRATION_HOURS));

        tokenRepository.save(resetToken);

        String resetLink = "http://localhost:8080/auth/resetPassword?token=" + resetToken.getUuid();
        emailService.sendEmail(email, "Password Reset", "Click to reset: " + resetLink);
    }

    public boolean validateToken(String token) {
        PasswordResetToken resetToken = tokenRepository.getPasswordResetTokenByUuid(UUID.fromString(token));
        if (resetToken == null) return false;
        return resetToken.getExpiryDate().isAfter(ZonedDateTime.now());
    }
}
