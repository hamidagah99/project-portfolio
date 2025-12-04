package de.ateam.veranstaltungsmanagement.views.landing;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;

@PageTitle("Dashboard")
public class DashboardView extends VerticalLayout {
    private final AuthService authService;

    DashboardView(AuthService authService) {
        this.authService = authService;

        add(new H1("Dashboard Page"), new Paragraph("Internal, only accessible when logged in. Content to follow."));
    }
}
