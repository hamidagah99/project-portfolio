package de.ateam.veranstaltungsmanagement.views.landing;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;

@Route(value = "home", layout = MainLayout.class)
@PageTitle("Landing")
public class LandingView extends VerticalLayout {
    LandingView() {

        add(new H1("Landing Page"), new Paragraph("Content to follow."));
    }
}
