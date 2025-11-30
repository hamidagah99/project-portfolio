package de.ateam.veranstaltungsmanagement.data.service;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.router.RouteConfiguration;
import de.ateam.veranstaltungsmanagement.data.entity.Role;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;
import de.ateam.veranstaltungsmanagement.views.landing.DashboardView;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AuthService {

    public record AuthorizedRoute(String path, String name, Class<? extends Component> view) {}

    public static class AuthException extends Exception {
        public AuthException(String message) {
            super(message);
        }
    }

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void authenticate(String email, String password) throws AuthException {
        User user = userRepository.getUserByEmail(email);
        if (user != null && user.checkPassword(password)) {
            createRoutes(user.getRole());
        } else {
            throw new AuthException("Invalid email or password");
        }
    }

    public void register(User user) {
        Argon2PasswordEncoder arg2SpringSecurity = new Argon2PasswordEncoder(16, 32, 1, 60000, 10);
        user.setArgon2hash(arg2SpringSecurity.encode(user.getArgon2hash()));
        if (getUserRepositoryCount() == 0) {
            user.setRole(Role.ADMIN);
        } else {
            user.setRole(Role.PARTICIPANT);
        }
        userRepository.save(user);
    }

    public void updatePassword(User user, String newPassword) {
        Argon2PasswordEncoder arg2SpringSecurity = new Argon2PasswordEncoder(16, 32, 1, 60000, 10);
        user.setArgon2hash(arg2SpringSecurity.encode(newPassword));
        userRepository.save(user);
    }

    private void createRoutes(Role role) {
        getAuthorizedRoutes(role)
                .forEach(route -> RouteConfiguration.forSessionScope().setRoute(route.path, route.view, MainLayout.class));    }

    public List<AuthorizedRoute> getAuthorizedRoutes(Role role) {
        ArrayList<AuthorizedRoute> routes = new ArrayList<>();

        if(role.equals(Role.PARTICIPANT)) {
            routes.add(new AuthorizedRoute("dashboard", "Dashboard", DashboardView.class));
        } else if (role.equals(Role.ADMIN)) {
            routes.add(new AuthorizedRoute("dashboard", "Dashboard", DashboardView.class));
        }

        return routes;
    }

    public long getUserRepositoryCount() {
        if (userRepository != null && userRepository.count() == 0) {
            return userRepository.count();
        } else {
            return -1;
        }
    }
}
