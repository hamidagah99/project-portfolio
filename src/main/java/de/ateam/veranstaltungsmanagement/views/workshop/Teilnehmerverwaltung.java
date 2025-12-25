package de.ateam.veranstaltungsmanagement.views.workshop;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import de.ateam.veranstaltungsmanagement.data.entity.Participant;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopService;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;
import jakarta.annotation.security.PermitAll;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@PermitAll
@Menu(order = 6, icon = "vaadin:users", title = "Teilnehmerverwaltung")
@Route(value = "teilnehmerverwaltung", layout = MainLayout.class)
@PageTitle("Teilnehmerverwaltung")
public class Teilnehmerverwaltung extends VerticalLayout {

    private final WorkshopService workshopService;
    private final UserRepository userRepository;

    private final Grid<Participant> participantsGrid = new Grid<>(Participant.class, false);
    private final ComboBox<User> userSelect = new ComboBox<>();
    private final Anchor exportAnchor = new Anchor();

    private Workshop currentWorkshop;

    public Teilnehmerverwaltung(
            WorkshopService workshopService,
            UserRepository userRepository
    ) {
        this.workshopService = workshopService;
        this.userRepository = userRepository;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(
                new H1("Teilnehmerverwaltung"),
                new Paragraph("Bitte wählen Sie zuerst einen Workshop aus.")
        );

        configureGrid();
        configureUserSelect();

        Button addBtn = new Button("Hinzufügen", VaadinIcon.PLUS.create());
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.addClickListener(e -> addParticipant());

        exportAnchor.getElement().setAttribute("download", true);
        exportAnchor.add(new Button("Export CSV", VaadinIcon.FILE_TABLE.create()));

        HorizontalLayout actions = new HorizontalLayout(userSelect, addBtn, exportAnchor);
        actions.setAlignItems(Alignment.END);

        add(actions, participantsGrid);
    }

    private void configureGrid() {
        participantsGrid.addColumn(p -> p.getUser().getFirstName()).setHeader("Vorname");
        participantsGrid.addColumn(p -> p.getUser().getLastName()).setHeader("Nachname");
        participantsGrid.addColumn(p -> p.getUser().getEmail()).setHeader("E-Mail");

        participantsGrid.addComponentColumn(p -> {
            Button remove = new Button(VaadinIcon.TRASH.create());
            remove.addThemeVariants(
                    ButtonVariant.LUMO_ERROR,
                    ButtonVariant.LUMO_TERTIARY_INLINE,
                    ButtonVariant.LUMO_SMALL
            );
            remove.addClickListener(e -> removeParticipant(p));
            return remove;
        }).setHeader("Aktion");

        participantsGrid.setSizeFull();
    }

    private void configureUserSelect() {
        userSelect.setLabel("Teilnehmende hinzufügen");
        userSelect.setWidth("400px");
        userSelect.setItemLabelGenerator(u ->
                u.getFirstName() + " " +
                        u.getLastName() + " (" +
                        u.getEmail() + ")"
        );
    }

    private void addParticipant() {
        if (currentWorkshop == null) return;
        User user = userSelect.getValue();
        if (user == null) return;

        workshopService.addParticipant(currentWorkshop.getUuid(), user);
        refresh();
    }

    private void removeParticipant(Participant participant) {
        if (currentWorkshop == null) return;

        workshopService.removeParticipant(currentWorkshop.getUuid(), participant);
        refresh();
    }

    private void refresh() {
        Set<UUID> participantIds = currentWorkshop.getParticipants()
                .stream()
                .map(p -> p.getUser().getUuid())
                .collect(Collectors.toSet());

        List<User> availableUsers = userRepository.findAll()
                .stream()
                .filter(u -> !participantIds.contains(u.getUuid()))
                .toList();

        participantsGrid.setItems(currentWorkshop.getParticipants());
        userSelect.setItems(availableUsers);

        exportAnchor.setHref(createExport());
    }

    private StreamResource createExport() {
        return new StreamResource("participants.csv", () -> {
            StringBuilder csv = new StringBuilder("Vorname;Nachname;Email\n");
            if (currentWorkshop != null) {
                for (Participant p : currentWorkshop.getParticipants()) {
                    csv.append(p.getUser().getFirstName()).append(";")
                            .append(p.getUser().getLastName()).append(";")
                            .append(p.getUser().getEmail()).append("\n");
                }
            }
            return new ByteArrayInputStream(csv.toString().getBytes(StandardCharsets.UTF_8));
        });
    }
}
