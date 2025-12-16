package de.ateam.veranstaltungsmanagement.views.workshop;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.repository.WorkshopRepository;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;
import jakarta.annotation.security.PermitAll;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Route(value = "workshop-participants", layout = MainLayout.class)
@PageTitle("Teilnehmende anzeigen")
@SpringComponent
@UIScope
@PermitAll // change later so that only admin has permit
public class WorkshopParticipantsView extends VerticalLayout implements HasUrlParameter<String> {

    private final WorkshopRepository workshopRepository;
    private Grid<User> grid;
    private List<User> participants;

    public WorkshopParticipantsView(WorkshopRepository workshopRepository) {
        this.workshopRepository = workshopRepository;
        this.setSizeFull();
        this.setPadding(true);

        add(new H2("Teilnehmende anzeigen"));

        // buttons
        HorizontalLayout buttons = new HorizontalLayout();

        Button excelBtn = new Button("Export Excel", VaadinIcon.TABLE.create());
        excelBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Anchor excelLink = new Anchor(new StreamResource("teilnehmende.csv", this::createCsvContent), "");
        excelLink.getElement().setAttribute("download", true);
        excelLink.add(excelBtn);

        Button pdfBtn = new Button("Export PDF", VaadinIcon.FILE_TEXT.create());
        pdfBtn.addClickListener(e -> this.getUI().ifPresent(ui -> ui.getPage().executeJs("print();")));

        buttons.add(excelLink, pdfBtn);
        add(buttons);


        grid = new Grid<>(User.class, false);
        grid.addColumn(User::getFirstName).setHeader("Vorname").setAutoWidth(true);
        grid.addColumn(User::getLastName).setHeader("Nachname").setAutoWidth(true);
        grid.addColumn(User::getEmail).setHeader("Email").setAutoWidth(true);

        add(grid);
    }

    @Override
    public void setParameter(BeforeEvent event, String parameter) {
        try {
            UUID workshopId = UUID.fromString(parameter);


            this.participants = workshopRepository.findUsersByWorkshopId(workshopId);

            if (participants != null && !participants.isEmpty()) {
                grid.setItems(participants);
            } else {
                Notification.show("Keine Teilnehmer gefunden.");
            }
        } catch (Exception e) {
            Notification.show("Fehler: " + e.getMessage());
        }
    }

    // CSV export
    private ByteArrayInputStream createCsvContent() {
        StringBuilder csv = new StringBuilder();
        csv.append("Vorname;Nachname;Email;Status\n");

        if (participants != null) {
            for (User u : participants) {
                csv.append(u.getFirstName()).append(";")
                        .append(u.getLastName()).append(";")
                        .append(u.getEmail()).append(";")
                        .append("Angemeldet").append("\n");
            }
        }
        return new ByteArrayInputStream(csv.toString().getBytes(StandardCharsets.UTF_8));
    }
}