package de.ateam.veranstaltungsmanagement.views.participant;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import de.ateam.veranstaltungsmanagement.data.entity.Participant;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.ParticipantStatus;
import de.ateam.veranstaltungsmanagement.data.repository.ParticipantRepository;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopService;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;
import jakarta.annotation.security.PermitAll;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@PermitAll
@Menu(order = 6, icon = "vaadin:users", title = "Teilnehmerübersicht")
@Route(value = "teilnehmer-uebersicht", layout = MainLayout.class)
@PageTitle("Teilnehmerübersicht")
public class TeilnehmerUebersichtView extends VerticalLayout {

    private final WorkshopService workshopService;
    private final ParticipantRepository participantRepository;

    private final Grid<Participant> participantGrid = new Grid<>(Participant.class, false);

    private TextField nameFilter;
    private ComboBox<Workshop> workshopFilter;
    private ComboBox<ParticipantStatus> statusFilter;
    private ComboBox<String> affiliationFilter;
    private ComboBox<String> roleFilter;
    private Anchor exportAnchor;

    public TeilnehmerUebersichtView(WorkshopService workshopService, ParticipantRepository participantRepository) {
        this.workshopService = workshopService;
        this.participantRepository = participantRepository;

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
        nameFilter = new TextField("Name suchen");
        nameFilter.addValueChangeListener(e -> refreshGrid());

        workshopFilter = new ComboBox<>("Workshop");
        workshopFilter.setItems(workshopService.findAll());
        workshopFilter.setItemLabelGenerator(Workshop::getTitle);
        workshopFilter.addValueChangeListener(e -> refreshGrid());

        statusFilter = new ComboBox<>("Status");
        statusFilter.setItems(ParticipantStatus.values());
        statusFilter.addValueChangeListener(e -> refreshGrid());

        affiliationFilter = new ComboBox<>("Affiliation");
        affiliationFilter.setItems("INTERN", "EXTERN");
        affiliationFilter.addValueChangeListener(e -> refreshGrid());

        roleFilter = new ComboBox<>("Rolle");
        roleFilter.setItems("PARTICIPANT", "TRAINER", "MANAGER");
        roleFilter.addValueChangeListener(e -> refreshGrid());

        exportAnchor = new Anchor();
        exportAnchor.getElement().setAttribute("download", true);
        Button exportBtn = new Button("Export Excel", VaadinIcon.FILE_TABLE.create());
        exportBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        exportBtn.addClickListener(e -> exportAnchor.setHref(createCsvDataUri()));
        exportAnchor.add(exportBtn);

        HorizontalLayout toolbar = new HorizontalLayout(nameFilter, workshopFilter, statusFilter,
                affiliationFilter, roleFilter, exportAnchor);
        toolbar.setAlignItems(Alignment.END);
        toolbar.setWidthFull();
        add(toolbar);
    }

    private void configureGrid() {
        participantGrid.addColumn(p -> p.getUser() != null ? p.getUser().getFirstName() : "—").setHeader("Vorname");
        participantGrid.addColumn(p -> p.getUser() != null ? p.getUser().getLastName() : "—").setHeader("Nachname");
        participantGrid.addColumn(p -> p.getUser() != null ? p.getUser().getEmail() : "—").setHeader("E-Mail");
        participantGrid.addColumn(p -> p.getStatus() != null ? p.getStatus().name() : "—").setHeader("Status");
        participantGrid.addColumn(p -> p.getUser() != null && p.getUser().getAffiliation() != null
                ? p.getUser().getAffiliation().name() : "—").setHeader("Intern/Extern");
        participantGrid.addColumn(p -> p.getUser() != null && p.getUser().getRole() != null
                ? p.getUser().getRole().name() : "—").setHeader("Rolle");
        participantGrid.addComponentColumn(p -> {
            String workshops = p.getWorkshop() != null
                    ? p.getWorkshop().stream().map(Workshop::getTitle).collect(Collectors.joining(", "))
                    : "—";
            return new Span(workshops);
        }).setHeader("Workshops");
        participantGrid.setSizeFull();
    }

    private void refreshGrid() {
        List<Participant> participants = participantRepository.findAllWithUserAndWorkshops();

        if (!nameFilter.isEmpty()) {
            String f = nameFilter.getValue().toLowerCase();
            participants = participants.stream()
                    .filter(p -> p.getUser() != null &&
                            ((p.getUser().getFirstName() != null && p.getUser().getFirstName().toLowerCase().contains(f))
                                    || (p.getUser().getLastName() != null && p.getUser().getLastName().toLowerCase().contains(f))))
                    .collect(Collectors.toList());
        }

        if (workshopFilter.getValue() != null) {
            Workshop ws = workshopFilter.getValue();
            participants = participants.stream()
                    .filter(p -> p.getWorkshop() != null && p.getWorkshop().contains(ws))
                    .collect(Collectors.toList());
        }

        if (statusFilter.getValue() != null) {
            participants = participants.stream()
                    .filter(p -> p.getStatus() == statusFilter.getValue())
                    .collect(Collectors.toList());
        }

        if (affiliationFilter.getValue() != null) {
            String aff = affiliationFilter.getValue();
            participants = participants.stream()
                    .filter(p -> p.getUser() != null && p.getUser().getAffiliation() != null
                            && p.getUser().getAffiliation().name().equals(aff))
                    .collect(Collectors.toList());
        }

        if (roleFilter.getValue() != null) {
            String role = roleFilter.getValue();
            participants = participants.stream()
                    .filter(p -> p.getUser() != null && p.getUser().getRole() != null
                            && p.getUser().getRole().name().equals(role))
                    .collect(Collectors.toList());
        }

        participantGrid.setItems(participants);
    }

    private String createCsvDataUri() {
        StringBuilder csv = new StringBuilder("Vorname;Nachname;Email;Status\n");
        participantRepository.findAllWithUserAndWorkshops().forEach(p ->
                csv.append(p.getUser() != null ? p.getUser().getFirstName() : "").append(";")
                        .append(p.getUser() != null ? p.getUser().getLastName() : "").append(";")
                        .append(p.getUser() != null ? p.getUser().getEmail() : "").append(";")
                        .append(p.getStatus() != null ? p.getStatus().name() : "")
                        .append("\n")
        );
        return "data:text/csv;charset=utf-8," +
                URLEncoder.encode(csv.toString(), StandardCharsets.UTF_8);
    }
}
