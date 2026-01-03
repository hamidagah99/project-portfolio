package de.ateam.veranstaltungsmanagement.views.landing;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

public class DashboardView extends VerticalLayout {

    DashboardView() {
        add(new H1("Dashboard Page"), new Paragraph("Internal, only accessible when logged in. Content to follow."));
    }
}