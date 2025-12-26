package de.ateam.veranstaltungsmanagement.views.participant;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import de.ateam.veranstaltungsmanagement.data.entity.Participant;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.ParticipantStatus;
import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopService;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;
import jakarta.annotation.security.PermitAll;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@PermitAll
@Menu(order = 6, icon = "vaadin:users", title = "Teilnehmerübersicht")
@Route(value = "teilnehmer-uebersicht", layout = MainLayout.class)
@PageTitle("Teilnehmerübersicht")
public class TeilnehmerUebersichtView extends VerticalLayout {

    private final WorkshopService workshopService;
    private final UserRepository userRepository;

    private final Grid<Participant> participantGrid = new Grid<>(Participant.class, false);

    private TextField nameFilter;
    private ComboBox<Workshop> workshopFilter;
    private ComboBox<ParticipantStatus> statusFilter;
    private ComboBox<String> affiliationFilter;
    private ComboBox<String> roleFilter;

    private Button exportExcelBtn;
    private Anchor exportAnchor;

    public TeilnehmerUebersichtView(WorkshopService workshopService, UserRepository userRepository) {
        this.workshopService = workshopService;
        this.userRepository = userRepository;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H1("Teilnehmerübersicht"));
        createToolbar();
        configureGrid();

        add(participantGrid);
        refreshGrid();
    }

    private void createToolbar() {
        // Filter Name
        nameFilter = new TextField("Name suchen");
        nameFilter.setPlaceholder("Vor- oder Nachname");
        nameFilter.addValueChangeListener(e -> refreshGrid());

        // Filter Workshop
        workshopFilter = new ComboBox<>("Workshop");
        workshopFilter.setItems(workshopService.findAll());
        workshopFilter.setItemLabelGenerator(Workshop::getTitle);
        workshopFilter.addValueChangeListener(e -> refreshGrid());

        // Filter Status
        statusFilter = new ComboBox<>("Status");
        statusFilter.setItems(ParticipantStatus.values());
        statusFilter.addValueChangeListener(e -> refreshGrid());

        // Filter Intern/Extern
        affiliationFilter = new ComboBox<>("Affiliation");
        affiliationFilter.setItems("INTERN", "EXTERN");
        affiliationFilter.addValueChangeListener(e -> refreshGrid());

        // Filter Rolle
        roleFilter = new ComboBox<>("Rolle");
        roleFilter.setItems("PARTICIPANT", "TRAINER", "MANAGER");
        roleFilter.addValueChangeListener(e -> refreshGrid());

        // Export Excel Button
        exportAnchor = new Anchor();
        exportAnchor.getElement().setAttribute("download", true);
        exportExcelBtn = new Button("Export Excel", VaadinIcon.FILE_TABLE.create());
        exportExcelBtn.addClickListener(e -> exportAnchor.setHref(getStreamResource()));
        exportAnchor.add(exportExcelBtn);

        HorizontalLayout toolbar = new HorizontalLayout(
                nameFilter, workshopFilter, statusFilter, affiliationFilter, roleFilter,
                exportAnchor
        );
        toolbar.setAlignItems(Alignment.END);
        toolbar.setWidthFull();
        toolbar.setSpacing(true);
        add(toolbar);
    }

    private void configureGrid() {
        participantGrid.addColumn(p -> p.getUser().getFirstName()).setHeader("Vorname");
        participantGrid.addColumn(p -> p.getUser().getLastName()).setHeader("Nachname");
        participantGrid.addColumn(p -> p.getUser().getEmail()).setHeader("E-Mail");
        participantGrid.addColumn(p -> p.getStatus().name()).setHeader("Status");
        participantGrid.addColumn(p -> p.getUser().getAffiliation() != null ? p.getUser().getAffiliation().name() : "")
                .setHeader("Intern/Extern");
        participantGrid.addColumn(p -> p.getUser().getRole() != null ? p.getUser().getRole().name() : "")
                .setHeader("Rolle");
        participantGrid.addComponentColumn(p -> {
            String workshops = p.getWorkshop() != null
                    ? p.getWorkshop().stream().map(Workshop::getTitle).collect(Collectors.joining(", "))
                    : "";
            return new Span(workshops);
        }).setHeader("Workshops");
        participantGrid.setSizeFull();
    }

    private void refreshGrid() {
        List<Participant> participants = userRepository.findAll().stream()
                .map(User::getParticipant)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // Name Filter
        if (nameFilter.getValue() != null && !nameFilter.getValue().isEmpty()) {
            String filter = nameFilter.getValue().toLowerCase();
            participants = participants.stream()
                    .filter(p -> p.getUser().getFirstName().toLowerCase().contains(filter)
                            || p.getUser().getLastName().toLowerCase().contains(filter))
                    .collect(Collectors.toList());
        }

        // Workshop Filter
        if (workshopFilter.getValue() != null) {
            Workshop ws = workshopFilter.getValue();
            participants = participants.stream()
                    .filter(p -> p.getWorkshop() != null && p.getWorkshop().contains(ws))
                    .collect(Collectors.toList());
        }

        // Status Filter
        if (statusFilter.getValue() != null) {
            ParticipantStatus status = statusFilter.getValue();
            participants = participants.stream()
                    .filter(p -> p.getStatus() == status)
                    .collect(Collectors.toList());
        }

        // Affiliation Filter
        if (affiliationFilter.getValue() != null) {
            String aff = affiliationFilter.getValue();
            participants = participants.stream()
                    .filter(p -> p.getUser().getAffiliation() != null && p.getUser().getAffiliation().name().equals(aff))
                    .collect(Collectors.toList());
        }

        // Role Filter
        if (roleFilter.getValue() != null) {
            String role = roleFilter.getValue();
            participants = participants.stream()
                    .filter(p -> p.getUser().getRole() != null && p.getUser().getRole().name().equals(role))
                    .collect(Collectors.toList());
        }

        participantGrid.setItems(participants);
    }

    private String getStreamResource() {
        // Generiere CSV als Data-URI
        StringBuilder csv = new StringBuilder();
        csv.append("Vorname;Nachname;Email;Status\n");
        userRepository.findAll().stream()
                .map(User::getParticipant)
                .filter(Objects::nonNull)
                .forEach(p -> csv.append(p.getUser().getFirstName()).append(";")
                        .append(p.getUser().getLastName()).append(";")
                        .append(p.getUser().getEmail()).append(";")
                        .append(p.getStatus().name()).append("\n"));

        // Data URI
        return "data:text/csv;charset=utf-8," + java.net.URLEncoder.encode(csv.toString(), StandardCharsets.UTF_8);
    }
}
