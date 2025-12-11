package de.ateam.veranstaltungsmanagement.views.workshop;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import de.ateam.veranstaltungsmanagement.data.entity.Participant;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopService;

import java.util.List;
import java.util.UUID;

@Route("workshops")
public class WorkshopsDetailView extends VerticalLayout implements HasUrlParameter<String> {

    private final H1 titleField = new H1();
    private final Paragraph description = new Paragraph();

    private final WorkshopService workshopService;
    private final UserRepository userRepository;

    private Grid<Participant> participantsGrid;
    private Select<User> userSelect;
    private Button addParticipantBtn;

    private UUID currentWorkshopUuid;

    public WorkshopsDetailView(WorkshopService workshopService, UserRepository userRepository) {
        this.workshopService = workshopService;
        this.userRepository = userRepository;

        this.setSizeFull();
        this.setPadding(true);

        RouterLink backLink = new RouterLink("Zurück zur Übersicht", WorkshopsView.class);
        this.add(backLink);

        this.add(titleField);
        this.add(description);

        // Participants management UI
        participantsGrid = new Grid<>(Participant.class, false);
        participantsGrid.addColumn(participant -> participant.getUser().getFirstName()).setHeader("Vorname");
        participantsGrid.addColumn(participant -> participant.getUser().getLastName()).setHeader("Nachname");
        participantsGrid.addColumn(participant -> participant.getUser().getEmail()).setHeader("E-Mail");
        participantsGrid.addComponentColumn(user -> {
            Button remove = new Button(VaadinIcon.TRASH.create());
            remove.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
            remove.addClickListener(e -> {
                if (currentWorkshopUuid != null) {
                    workshopService.removeParticipant(currentWorkshopUuid, user.getUuid());
                    refreshParticipants();
                }
            });
            return remove;
        }).setHeader("Aktion");

        userSelect = new Select<>();
        userSelect.setLabel("Teilnehmende hinzufügen");
        userSelect.setItemLabelGenerator(u -> (u.getFirstName() != null ? u.getFirstName() : "") + " " + (u.getLastName() != null ? u.getLastName() : "") + " (" + u.getEmail() + ")");
        userSelect.setWidth("400px");

        addParticipantBtn = new Button("Hinzufügen", VaadinIcon.PLUS.create());
        addParticipantBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addParticipantBtn.addClickListener(e -> {
            User selected = userSelect.getValue();
            if (selected != null && currentWorkshopUuid != null) {
                workshopService.addParticipant(currentWorkshopUuid, selected);
                userSelect.clear();
                refreshParticipants();
            }
        });

        HorizontalLayout addBar = new HorizontalLayout(userSelect, addParticipantBtn);
        addBar.setAlignItems(Alignment.END);

        this.add(new Paragraph("Teilnehmende"), addBar, participantsGrid);

        this.add(new Paragraph("Hier stehen später Trainer, Raum und Inhalte..."));
    }

    private void refreshParticipants() {
        if (currentWorkshopUuid == null) return;
        Workshop ws = workshopService.getById(currentWorkshopUuid);
        participantsGrid.setItems(ws.getParticipants());

        // Only offer users that are not yet participants
        List<User> allUsers = userRepository.findAll();
        allUsers.removeAll(ws.getParticipants());
        userSelect.setItems(allUsers);
    }

    @Override
    public void setParameter(BeforeEvent event, String parameter) {
        // Reset UI first
        participantsGrid.setItems();
        userSelect.setItems();
        titleField.setText("");
        description.setText("");
        currentWorkshopUuid = null;

        try {
            currentWorkshopUuid = UUID.fromString(parameter);
        } catch (IllegalArgumentException ex) {
            titleField.setText("Workshop nicht gefunden");
            description.setText("Ungültige Workshop-ID: " + parameter);
            return;
        }

        try {
            Workshop ws = workshopService.getById(currentWorkshopUuid);
            titleField.setText("Details für: " + ws.getTitle());
            description.setText("Workshop-ID: " + currentWorkshopUuid);
            refreshParticipants();
        } catch (RuntimeException ex) {
            // Handle cases where the workshop is not present in DB (e.g., NoSuchElementException)
            currentWorkshopUuid = null;
            titleField.setText("Workshop nicht gefunden");
            description.setText("Kein Workshop mit ID: " + parameter);
        }
    }
}
