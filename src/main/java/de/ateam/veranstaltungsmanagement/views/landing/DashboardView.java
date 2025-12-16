package de.ateam.veranstaltungsmanagement.views.landing;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;
import jakarta.annotation.security.PermitAll;

@PermitAll
@Menu(order = 3, icon = "lumo:dashboard", title = "Dashboard")
@Route(value = "dashboard", layout = MainLayout.class)
@PageTitle("Dashboard")
public class DashboardView extends VerticalLayout {
    private final AuthService authService;

    DashboardView(AuthService authService) {
        this.authService = authService;

        add(new H1("Dashboard Page"), new Paragraph("Internal, only accessible when logged in. Content to follow."));
    }
}