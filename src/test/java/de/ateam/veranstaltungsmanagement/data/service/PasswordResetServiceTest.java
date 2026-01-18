package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.PasswordResetToken;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.repository.PasswordResetTokenRepository;
import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.ZonedDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PasswordResetServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordResetTokenRepository tokenRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private PasswordResetService passwordResetService;

    private User testUser;
    private PasswordResetToken testToken;
    private UUID validUuid;

    @BeforeEach
    public void setup() {
        validUuid = UUID.randomUUID();

        testUser = new User();
        testUser.setEmail("test@example.com");
        testUser.setUuid(UUID.randomUUID());

        testToken = new PasswordResetToken();
        testToken.setUuid(validUuid);
        testToken.setUser(testUser);
        testToken.setExpiryDate(ZonedDateTime.now().plusHours(1));
    }

    @Test
    public void testCreatePasswordResetToken_Success() {
        when(userRepository.getUserByEmail("test@example.com")).thenReturn(testUser);
        when(tokenRepository.getPasswordResetTokenByUser(testUser)).thenReturn(null);

        when(tokenRepository.save(any(PasswordResetToken.class))).thenAnswer(invocation -> {
            PasswordResetToken t = invocation.getArgument(0);
            t.setUuid(validUuid);
            return t;
        });

        passwordResetService.createPasswordResetToken("test@example.com");

        verify(tokenRepository).save(any(PasswordResetToken.class));
        verify(emailService).sendEmail(eq("test@example.com"), eq("Password Reset"), contains(validUuid.toString()));
    }

    @Test
    public void testCreatePasswordResetToken_UserNotFound() {
        when(userRepository.getUserByEmail("unknown@example.com")).thenReturn(null);

        passwordResetService.createPasswordResetToken("unknown@example.com");

        verify(tokenRepository, never()).save(any());
        verify(emailService, never()).sendEmail(any(), any(), any());
    }

    @Test
    public void testCreatePasswordResetToken_DeletesOldToken() {
        PasswordResetToken oldToken = new PasswordResetToken();
        when(userRepository.getUserByEmail("test@example.com")).thenReturn(testUser);
        when(tokenRepository.getPasswordResetTokenByUser(testUser)).thenReturn(oldToken);

        when(tokenRepository.save(any(PasswordResetToken.class))).thenAnswer(i -> {
            PasswordResetToken t = i.getArgument(0);
            t.setUuid(validUuid);
            return t;
        });

        passwordResetService.createPasswordResetToken("test@example.com");

        verify(tokenRepository).delete(oldToken);
        verify(tokenRepository).save(any(PasswordResetToken.class));
    }

    @Test
    public void testValidateToken_Valid() {
        testToken.setExpiryDate(ZonedDateTime.now().plusHours(1));
        when(tokenRepository.getPasswordResetTokenByUuid(validUuid)).thenReturn(testToken);

        boolean isValid = passwordResetService.validateToken(validUuid.toString());

        Assertions.assertTrue(isValid);
    }

    @Test
    public void testValidateToken_Expired() {
        testToken.setExpiryDate(ZonedDateTime.now().minusHours(1));
        when(tokenRepository.getPasswordResetTokenByUuid(validUuid)).thenReturn(testToken);

        boolean isValid = passwordResetService.validateToken(validUuid.toString());

        Assertions.assertFalse(isValid);
    }

    @Test
    public void testValidateToken_NotFound() {
        when(tokenRepository.getPasswordResetTokenByUuid(validUuid)).thenReturn(null);

        boolean isValid = passwordResetService.validateToken(validUuid.toString());

        Assertions.assertFalse(isValid);
    }
}