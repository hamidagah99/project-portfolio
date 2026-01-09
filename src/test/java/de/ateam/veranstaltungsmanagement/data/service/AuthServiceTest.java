package de.ateam.veranstaltungsmanagement.data.service;

import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

    private User testUser;

    @BeforeEach
    public void setup() {
        testUser = new User();
        //testUser.setUsername("test");
        testUser.setArgon2hash("test12341234");
    }

    @Test
    public void testRegisterSavesUser() {
        when(userRepository.count()).thenReturn(0L);
        authService.register(testUser);
        verify(userRepository, times(1)).save(testUser);
        verify(userRepository, atLeastOnce()).count();
    }


}
