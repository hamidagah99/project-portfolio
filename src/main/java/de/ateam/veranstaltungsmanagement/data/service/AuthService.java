package de.ateam.veranstaltungsmanagement.data.service;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.router.RouteConfiguration;
import de.ateam.veranstaltungsmanagement.data.entity.Role;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AuthService {

    public record AuthorizedRoute(String path, String name, Class<? extends Component> view) {

    };

    public static class AuthException extends Exception {
        public AuthException(String message) {
            super(message);
        }
    }

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;

        if (userRepository != null && userRepository.count() == 0) {
            userRepository.save(new User("", "", "admin@example.com", "password", Role.PARTICIPANT));
            userRepository.save(new User("", "", "user@example.com", "password", Role.ADMIN));
        }
    }

    public void authenticate(String email, String password) throws AuthException {
        User user = userRepository.getUserByEmail(email);
        if (user != null && user.checkPassword(password)) {
            createRoutes(user.getRole());
        } else {
            throw new AuthException("Invalid email or password");
        }
    }

    public void register(String email, String password) throws AuthException {
    }

    private void createRoutes(Role role) {
        getAuthorizedRoutes(role)
                .forEach(route -> RouteConfiguration.forSessionScope().setRoute(route.path, route.view, MainLayout.class));    }

    public List<AuthorizedRoute> getAuthorizedRoutes(Role role) {
        ArrayList<AuthorizedRoute> routes = new ArrayList<>();

        if(role.equals(Role.PARTICIPANT)) {
            routes.add(new AuthorizedRoute("dashboard", "Dashboard", MainLayout.class));
        } else if (role.equals(Role.ADMIN)) {
            routes.add(new AuthorizedRoute("dashboard", "Dashboard", MainLayout.class));
        }

        return routes;
    }
}
