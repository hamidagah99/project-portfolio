package de.ateam.veranstaltungsmanagement.data.service;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.RouteConfiguration;
import com.vaadin.flow.server.VaadinSession;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;
import de.ateam.veranstaltungsmanagement.views.base.Translatable;
import de.ateam.veranstaltungsmanagement.views.certificate.CertificateManagementView;
import de.ateam.veranstaltungsmanagement.views.event.EventTimeSlotsView;
import de.ateam.veranstaltungsmanagement.views.landing.DashboardView;
import de.ateam.veranstaltungsmanagement.views.participant.ParticipantManagementView;
import de.ateam.veranstaltungsmanagement.views.user.ProfileView;
import de.ateam.veranstaltungsmanagement.views.user.UserManagementView;
import de.ateam.veranstaltungsmanagement.views.workshop.WorkshopCalenderView;
import de.ateam.veranstaltungsmanagement.views.workshop.WorkshopManagementView;
import de.ateam.veranstaltungsmanagement.views.event.EventManagementView;
import de.ateam.veranstaltungsmanagement.views.workshop.WorkshopsDetailView;
import de.ateam.veranstaltungsmanagement.views.workshop.WorkshopsView;
import de.ateam.veranstaltungsmanagement.views.workshopType.WorkshopTypeManagementView;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AuthService implements Translatable {

    public record AuthorizedRoute(String path, String name, Class<? extends Component> view, boolean visible, VaadinIcon icon) {}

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
            VaadinSession.getCurrent().setAttribute(User.class, user);
            MainLayout mainLayout = (MainLayout) UI.getCurrent().getChildren()
                    .filter(c -> c instanceof MainLayout)
                    .findFirst()
                    .orElse(null);
            if (mainLayout != null) {
                mainLayout.updateFooter();
                mainLayout.updateNavbar();
            }
            createRoutes(user);
        } else {
            throw new AuthException("Invalid email or password");
        }
    }

    public void logout() {
        VaadinSession.getCurrent().getSession().invalidate();
        VaadinSession.getCurrent().close();
    }

    public void register(User user) {
        Argon2PasswordEncoder arg2SpringSecurity = new Argon2PasswordEncoder(16, 32, 1, 60000, 10);
        user.setArgon2hash(arg2SpringSecurity.encode(user.getArgon2hash()));
        user.setAdmin(getUserRepositoryCount() == 0);
        userRepository.save(user);
    }

    public void updatePassword(User user, String newPassword) {
        Argon2PasswordEncoder arg2SpringSecurity = new Argon2PasswordEncoder(16, 32, 1, 60000, 10);
        user.setArgon2hash(arg2SpringSecurity.encode(newPassword));
        userRepository.save(user);
    }

    @SuppressWarnings("unchecked")
    private void createRoutes(User user) {
        getAuthorizedRoutes(user)
                .forEach(route -> RouteConfiguration.forSessionScope().setRoute(route.path, route.view, MainLayout.class));    }

    public List<AuthorizedRoute> getAuthorizedRoutes(User user) {
        ArrayList<AuthorizedRoute> routes = new ArrayList<>();

        routes.add(new AuthorizedRoute("dashboard", getTranslation("dashboard.title"), DashboardView.class, true, VaadinIcon.DASHBOARD));
        routes.add(new AuthorizedRoute("workshops", getTranslation("workshop.view.title"), WorkshopsView.class, true, VaadinIcon.WORKPLACE));
        routes.add(new AuthorizedRoute("workshops", getTranslation("workshop.view.details.title"), WorkshopsDetailView.class, false, null));
        routes.add(new AuthorizedRoute("profile", getTranslation("user.profile.title"), ProfileView.class, false, null));
        if(user.isAdmin()) {
            routes.add(new AuthorizedRoute("workshop", getTranslation("verwalten"), WorkshopManagementView.class, true, VaadinIcon.COG));
            routes.add(new AuthorizedRoute("type", getTranslation("workshoptype.view.title"), WorkshopTypeManagementView.class, true, VaadinIcon.COGS));
            routes.add(new AuthorizedRoute("event", getTranslation("event.view.title"), EventManagementView.class, true, VaadinIcon.CALENDAR_CLOCK));
            routes.add(new AuthorizedRoute("timeslot", getTranslation("timeslot.view.title"), EventTimeSlotsView.class, false, null));
            routes.add(new AuthorizedRoute("certificate", getTranslation("certificate.view.title"), CertificateManagementView.class, true, VaadinIcon.SCALE_UNBALANCE));
            routes.add(new AuthorizedRoute("calender", getTranslation("view.calendar.title"), WorkshopCalenderView.class, true, VaadinIcon.CALENDAR_O));
            routes.add(new AuthorizedRoute("participant", getTranslation("participant.view.title"), ParticipantManagementView.class, true, VaadinIcon.USERS));
            routes.add(new AuthorizedRoute("user", getTranslation("user.view.title"), UserManagementView.class, true, VaadinIcon.USERS));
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
