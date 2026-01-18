package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Spy
    @InjectMocks
    private AuthService authService;

    private User testUser;

    @BeforeEach
    public void setup() {
        testUser = new User();
        testUser.setArgon2hash("test12341234");
        lenient().doReturn("test").when(authService).getTranslation(anyString());
    }

    @Test
    public void testRegisterSavesUser() {
        when(userRepository.count()).thenReturn(0L);
        authService.register(testUser);
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    public void testUpdatePasswordSavesUser() {
        authService.updatePassword(testUser, "newPass");
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    public void testGetUserRepositoryCount_ReturnsZero_WhenEmpty() {
        when(userRepository.count()).thenReturn(0L);
        Assertions.assertEquals(0, authService.getUserRepositoryCount());
    }

    @Test
    public void testGetUserRepositoryCount_ReturnsMinusOne_WhenNotEmpty() {
        when(userRepository.count()).thenReturn(5L);
        Assertions.assertEquals(-1, authService.getUserRepositoryCount());
    }

    @Test
    public void testGetAuthorizedRoutes_NormalUser() {
        testUser.setAdmin(false);
        var routes = authService.getAuthorizedRoutes(testUser);
        Assertions.assertEquals(3, routes.size());
    }

    @Test
    public void testGetAuthorizedRoutes_AdminUser() {
        testUser.setAdmin(true);
        var routes = authService.getAuthorizedRoutes(testUser);
        Assertions.assertEquals(8, routes.size());
    }
}