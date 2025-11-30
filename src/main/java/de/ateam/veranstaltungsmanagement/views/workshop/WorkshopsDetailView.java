package de.ateam.veranstaltungsmanagement.views.workshop;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;


@Route("workshops")
public class WorkshopsDetailView extends VerticalLayout implements HasUrlParameter<String> {

    private final H1 titleField = new H1();
    private final Paragraph description = new Paragraph();

    public WorkshopsDetailView() {
        this.setSizeFull();
        this.setPadding(true);

        //  "Back" button
        RouterLink backLink = new RouterLink("Zurück zur Übersicht", WorkshopsView.class);
        this.add(backLink);


        this.add(titleField);
        this.add(description);

        // Placeholder for more details later (/F 071/)
        this.add(new Paragraph("Hier stehen später Trainer, Raum und Inhalte..."));
    }

    //  runs automatically when the page loads with a parameter
    @Override
    public void setParameter(BeforeEvent event, String parameter) {
        // Update the page title
        titleField.setText("Details für: " + parameter);
        description.setText("Du betrachtest die Detailseite für den Kurs '" + parameter + "'.");
    }
}
