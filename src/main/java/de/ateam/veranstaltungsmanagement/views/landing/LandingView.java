package de.ateam.veranstaltungsmanagement.views.landing;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;
import de.ateam.veranstaltungsmanagement.views.auth.RegisterView;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;

@AnonymousAllowed
@Menu(order = 0, icon = "lumo:home", title = "Startseite")
@Route(value = "", layout = MainLayout.class)
@PageTitle("Landing")
public class LandingView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthService authService;

    LandingView(AuthService authService) {
        this.authService = authService;

        add(new H1("Landing Page"), new Paragraph("Openly accessible site, without login viewable. Content to follow."));

        for (int i = 1; i <= 30; i++) {
            var p = new Paragraph("Scrollbarer Inhalt Block " + i + ".");
            p.addClassNames(LumoUtility.Margin.Bottom.MEDIUM);
            add(p);
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
        if (authService.getUserRepositoryCount() == 0) {
            beforeEnterEvent.forwardTo(RegisterView.class);
        }
    }
}