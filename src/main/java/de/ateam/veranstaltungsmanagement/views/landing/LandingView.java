package de.ateam.veranstaltungsmanagement.views.landing;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;
import de.ateam.veranstaltungsmanagement.views.auth.RegisterView;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;

@Route(value = "home", layout = MainLayout.class)
@PageTitle("Landing")
public class LandingView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthService authService;

    LandingView(AuthService authService) {
        this.authService = authService;

        add(new H1("Landing Page"), new Paragraph("Openly accessible site, without login viewable. Content to follow."));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
        if (authService.getUserRepositoryCount() == 0) {
            beforeEnterEvent.forwardTo(RegisterView.class);
        }
    }
}
