package de.ateam.veranstaltungsmanagement.views.participant;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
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
import java.util.*;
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
    private ComboBox<String> statusFilter;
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
        // Name Filter
        nameFilter = new TextField("Name suchen");
        nameFilter.addValueChangeListener(e -> refreshGrid());

        // Workshop Filter
        workshopFilter = new ComboBox<>("Workshop");
        List<Workshop> workshops = new ArrayList<>();
        Workshop allWorkshops = new Workshop();
        allWorkshops.setTitle("Alle");
        workshops.add(allWorkshops);
        workshops.addAll(workshopService.findAll());
        workshopFilter.setItems(workshops);
        workshopFilter.setItemLabelGenerator(Workshop::getTitle);
        workshopFilter.setValue(allWorkshops); // Standardmäßig "Alle" auswählen
        workshopFilter.addValueChangeListener(e -> refreshGrid());

        // Status Filter
        statusFilter = new ComboBox<>("Status");
        List<String> statuses = new ArrayList<>();
        statuses.add("Alle");
        for (ParticipantStatus s : ParticipantStatus.values()) {
            statuses.add(s.name());
        }
        statusFilter.setItems(statuses);
        statusFilter.setValue("Alle");
        statusFilter.addValueChangeListener(e -> refreshGrid());

        // Affiliation Filter
        affiliationFilter = new ComboBox<>("Affiliation");
        affiliationFilter.setItems("Alle", "INTERN", "EXTERN");
        affiliationFilter.setValue("Alle");
        affiliationFilter.addValueChangeListener(e -> refreshGrid());

        // Role Filter - dynamisch alle vorhandenen Rollen
        roleFilter = new ComboBox<>("Rolle");
        Set<String> roles = participantRepository.findAllWithUserAndWorkshops().stream()
                .map(p -> p.getUser() != null && p.getUser().getRole() != null ? p.getUser().getRole().name() : null)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        List<String> roleOptions = new ArrayList<>();
        roleOptions.add("Alle");
        roleOptions.addAll(roles);
        roleFilter.setItems(roleOptions);
        roleFilter.setValue("Alle");
        roleFilter.addValueChangeListener(e -> refreshGrid());

        // Export Button
        exportAnchor = new Anchor();
        exportAnchor.getElement().setAttribute("download", true);
        Button exportBtn = new Button("Export Excel", VaadinIcon.FILE_TABLE.create());
        exportBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        exportBtn.addClickListener(e -> exportAnchor.setHref(createCsvDataUri()));
        exportAnchor.add(exportBtn);

        HorizontalLayout toolbar = new HorizontalLayout(
                nameFilter, workshopFilter, statusFilter,
                affiliationFilter, roleFilter, exportAnchor
        );
        toolbar.setAlignItems(Alignment.END);
        toolbar.setWidthFull();
        add(toolbar);
    }

    private void configureGrid() {
        participantGrid.addColumn(p -> p.getUser() != null ? p.getUser().getFirstName() : "—").setHeader("Vorname").setSortable(true);
        participantGrid.addColumn(p -> p.getUser() != null ? p.getUser().getLastName() : "—").setHeader("Nachname").setSortable(true);
        participantGrid.addColumn(p -> p.getUser() != null ? p.getUser().getEmail() : "—").setHeader("E-Mail").setSortable(true);
        participantGrid.addColumn(p -> p.getStatus() != null ? p.getStatus().name() : "—").setHeader("Status").setSortable(true);
        participantGrid.addColumn(p -> p.getUser() != null && p.getUser().getAffiliation() != null
                ? p.getUser().getAffiliation().name() : "—").setHeader("Intern/Extern").setSortable(true);
        participantGrid.addColumn(p -> p.getUser() != null && p.getUser().getRole() != null
                ? p.getUser().getRole().name() : "—").setHeader("Rolle").setSortable(true);
        participantGrid.addComponentColumn(p -> {
            String workshops = p.getWorkshop() != null
                    ? p.getWorkshop().stream().map(Workshop::getTitle).collect(Collectors.joining(", "))
                    : "—";
            return new Span(workshops);
        }).setHeader("Workshops");

        // Action-Spalte für Workshops verwalten
        participantGrid.addComponentColumn(p -> {
            Button manageBtn = new Button("Workshops verwalten");
            manageBtn.addClickListener(e -> openWorkshopDialog(p));
            return manageBtn;
        }).setHeader("Aktionen");

        participantGrid.setSizeFull();
    }

    private void refreshGrid() {
        List<Participant> participants = participantRepository.findAllWithUserAndWorkshops();

        // Name Filter
        if (!nameFilter.isEmpty()) {
            String f = nameFilter.getValue().toLowerCase();
            participants = participants.stream()
                    .filter(p -> p.getUser() != null &&
                            ((p.getUser().getFirstName() != null && p.getUser().getFirstName().toLowerCase().contains(f))
                                    || (p.getUser().getLastName() != null && p.getUser().getLastName().toLowerCase().contains(f))))
                    .collect(Collectors.toList());
        }

        // Workshop Filter
        Workshop selectedWorkshop = workshopFilter.getValue();
        if (selectedWorkshop != null && !"Alle".equals(selectedWorkshop.getTitle())) {
            participants = participants.stream()
                    .filter(p -> p.getWorkshop() != null && p.getWorkshop().stream()
                            .anyMatch(w -> w.getTitle().equals(selectedWorkshop.getTitle())))
                    .collect(Collectors.toList());
        }

        // Status Filter
        String selectedStatus = statusFilter.getValue();
        if (selectedStatus != null && !"Alle".equals(selectedStatus)) {
            participants = participants.stream()
                    .filter(p -> p.getStatus() != null && p.getStatus().name().equals(selectedStatus))
                    .collect(Collectors.toList());
        }

        // Affiliation Filter
        String selectedAffiliation = affiliationFilter.getValue();
        if (selectedAffiliation != null && !"Alle".equals(selectedAffiliation)) {
            participants = participants.stream()
                    .filter(p -> {
                        if (p.getUser() == null || p.getUser().getAffiliation() == null) return false;
                        String aff = p.getUser().getAffiliation().name();
                        if ("INTERN".equals(selectedAffiliation)) return "BUW".equalsIgnoreCase(aff);
                        else return selectedAffiliation.equalsIgnoreCase(aff);
                    })
                    .collect(Collectors.toList());
        }

        // Role Filter
        String selectedRole = roleFilter.getValue();
        if (selectedRole != null && !"Alle".equals(selectedRole)) {
            participants = participants.stream()
                    .filter(p -> p.getUser() != null && p.getUser().getRole() != null
                            && p.getUser().getRole().name().equals(selectedRole))
                    .collect(Collectors.toList());
        }

        participantGrid.setItems(participants);
    }

    private void openWorkshopDialog(Participant participant) {
        Dialog dialog = new Dialog();
        dialog.setWidth("400px");
        dialog.setHeight("400px");

        List<Workshop> allWorkshops = workshopService.findAll();
        CheckboxGroup<Workshop> workshopCheckbox = new CheckboxGroup<>();
        workshopCheckbox.setLabel("Workshops auswählen");
        workshopCheckbox.setItems(allWorkshops);
        workshopCheckbox.setItemLabelGenerator(Workshop::getTitle);
        workshopCheckbox.setValue(new HashSet<>(participant.getWorkshop() != null ? participant.getWorkshop() : Collections.emptyList()));

        Button saveBtn = new Button("Speichern");
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveBtn.addClickListener(e -> {
            Set<Workshop> selected = workshopCheckbox.getValue();
            participant.setWorkshop(selected);
            participantRepository.save(participant);
            refreshGrid();
            dialog.close();
        });

        VerticalLayout layout = new VerticalLayout(workshopCheckbox, saveBtn);
        dialog.add(layout);
        dialog.open();
    }

    private String createCsvDataUri() {
        List<Participant> filtered = participantGrid.getListDataView().getItems().collect(Collectors.toList());
        StringBuilder csv = new StringBuilder("Vorname;Nachname;Email;Status;Intern/Extern;Rolle;Workshops\n");
        filtered.forEach(p ->
                csv.append(p.getUser() != null ? p.getUser().getFirstName() : "").append(";")
                        .append(p.getUser() != null ? p.getUser().getLastName() : "").append(";")
                        .append(p.getUser() != null ? p.getUser().getEmail() : "").append(";")
                        .append(p.getStatus() != null ? p.getStatus().name() : "").append(";")
                        .append(p.getUser() != null && p.getUser().getAffiliation() != null ? p.getUser().getAffiliation().name() : "").append(";")
                        .append(p.getUser() != null && p.getUser().getRole() != null ? p.getUser().getRole().name() : "").append(";")
                        .append(p.getWorkshop() != null ? p.getWorkshop().stream().map(Workshop::getTitle).collect(Collectors.joining(", ")) : "")
                        .append("\n")
        );
        return "data:text/csv;charset=utf-8," + URLEncoder.encode(csv.toString(), StandardCharsets.UTF_8);
    }
}
