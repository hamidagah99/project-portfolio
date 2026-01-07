package de.ateam.veranstaltungsmanagement.views.workshop;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import de.ateam.veranstaltungsmanagement.data.entity.Participant;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.ParticipantStatus;
import de.ateam.veranstaltungsmanagement.data.enums.Role;
import de.ateam.veranstaltungsmanagement.data.entity.User;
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
    private ComboBox<String> affiliationFilter;
    private ComboBox<String> roleFilter;
    private Anchor exportAnchor;

    public TeilnehmerUebersichtView(WorkshopService workshopService,
                                    ParticipantRepository participantRepository) {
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

    /* ============================================================
       TOOLBAR
       ============================================================ */
    private void createToolbar() {

        nameFilter = new TextField("Name suchen");
        nameFilter.addValueChangeListener(e -> refreshGrid());

        workshopFilter = new ComboBox<>("Workshop");
        List<Workshop> workshops = new ArrayList<>();
        Workshop all = new Workshop();
        all.setTitle("Alle");
        workshops.add(all);
        workshops.addAll(workshopService.findAll());
        workshopFilter.setItems(workshops);
        workshopFilter.setItemLabelGenerator(Workshop::getTitle);
        workshopFilter.setValue(all);
        workshopFilter.addValueChangeListener(e -> refreshGrid());

        ComboBox<String> statusFilter = new ComboBox<>("Status");
        List<String> statuses = new ArrayList<>();
        statuses.add("Alle");
        for (ParticipantStatus s : ParticipantStatus.values()) {
            statuses.add(s.name());
        }
        statusFilter.setItems(statuses);
        statusFilter.setValue("Alle");
        statusFilter.addValueChangeListener(e -> refreshGrid());

        affiliationFilter = new ComboBox<>("Affiliation");
        affiliationFilter.setItems("Alle", "INTERN", "EXTERN");
        affiliationFilter.setValue("Alle");
        affiliationFilter.addValueChangeListener(e -> refreshGrid());

        roleFilter = new ComboBox<>("Rolle");
        Set<String> roles = participantRepository.findAllWithUserAndWorkshops().stream()
                .map(p -> getRoleName(p.getUser()))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        List<String> roleOptions = new ArrayList<>();
        roleOptions.add("Alle");
        roleOptions.addAll(roles);
        roleFilter.setItems(roleOptions);
        roleFilter.setValue("Alle");
        roleFilter.addValueChangeListener(e -> refreshGrid());

        exportAnchor = new Anchor();
        exportAnchor.getElement().setAttribute("download", true);
        Button exportBtn = new Button("Export Excel", VaadinIcon.FILE_TABLE.create());
        exportBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        exportBtn.addClickListener(e ->
                exportAnchor.setHref(createCsvDataUri())
        );
        exportAnchor.add(exportBtn);

        HorizontalLayout toolbar = new HorizontalLayout(
                nameFilter,
                workshopFilter,
                statusFilter,
                affiliationFilter,
                roleFilter,
                exportAnchor
        );
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.END);

        add(toolbar);
    }

    /* ============================================================
       GRID
       ============================================================ */
    private void configureGrid() {

        participantGrid.addColumn(p ->
                p.getUser() != null ? p.getUser().getFirstName() : "—"
        ).setHeader("Vorname");

        participantGrid.addColumn(p ->
                p.getUser() != null ? p.getUser().getLastName() : "—"
        ).setHeader("Nachname");

        participantGrid.addColumn(p ->
                p.getUser() != null ? p.getUser().getEmail() : "—"
        ).setHeader("E-Mail");

        participantGrid.addColumn(p ->
                p.getStatus() != null ? p.getStatus().name() : "—"
        ).setHeader("Status");

        participantGrid.addColumn(p ->
                p.getUser() != null && p.getUser().getAffiliation() != null
                        ? p.getUser().getAffiliation().name()
                        : "—"
        ).setHeader("Intern/Extern");

        participantGrid.addColumn(p -> {
                String r = getRoleName(p.getUser());
                return r != null ? r : "—";
        }).setHeader("Rolle");

        participantGrid.addComponentColumn(p -> {
            String ws = p.getWorkshop() != null
                    ? p.getWorkshop().stream()
                    .map(Workshop::getTitle)
                    .collect(Collectors.joining(", "))
                    : "—";
            return new Span(ws);
        }).setHeader("Workshops");

        participantGrid.addComponentColumn(p -> {
            Button btn = new Button("Workshops verwalten");
            btn.addClickListener(e -> openWorkshopDialog(p));
            return btn;
        }).setHeader("Aktionen");

        participantGrid.setSizeFull();
    }

    /* ============================================================
       FILTER LOGIK (UNVERÄNDERT)
       ============================================================ */
    private void refreshGrid() {

        List<Participant> participants =
                participantRepository.findAllWithUserAndWorkshops();

        if (!nameFilter.isEmpty()) {
            String f = nameFilter.getValue().toLowerCase();
            participants = participants.stream()
                    .filter(p -> p.getUser() != null &&
                            ((p.getUser().getFirstName() != null &&
                                    p.getUser().getFirstName().toLowerCase().contains(f))
                                    ||
                                    (p.getUser().getLastName() != null &&
                                            p.getUser().getLastName().toLowerCase().contains(f))))
                    .collect(Collectors.toList());
        }

        Workshop selectedWorkshop = workshopFilter.getValue();
        if (selectedWorkshop != null && !"Alle".equals(selectedWorkshop.getTitle())) {
            participants = participants.stream()
                    .filter(p -> p.getWorkshop() != null &&
                            p.getWorkshop().stream()
                                    .anyMatch(w ->
                                            w.getTitle().equals(selectedWorkshop.getTitle())))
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

        String selectedRole = roleFilter.getValue();
        if (selectedRole != null && !"Alle".equals(selectedRole)) {
            participants = participants.stream()
                    .filter(p -> {
                        String r = getRoleName(p.getUser());
                        return r != null && r.equals(selectedRole);
                    })
                    .collect(Collectors.toList());
        }

        participantGrid.setItems(participants);
    }

    /* ============================================================
       ✅ NEUER WORKSHOP-DIALOG (MULTISELECT)
       ============================================================ */
    private void openWorkshopDialog(Participant participant) {

        Dialog dialog = new Dialog();
        dialog.setWidth("450px");

        MultiSelectComboBox<Workshop> workshopBox =
                new MultiSelectComboBox<>("Workshops");

        workshopBox.setItems(workshopService.findAll());
        workshopBox.setItemLabelGenerator(Workshop::getTitle);

        if (participant.getWorkshop() != null) {
            workshopBox.setValue(new HashSet<>(participant.getWorkshop()));
        }

        Button save = new Button("Speichern");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {

            participant.setWorkshop(new HashSet<>(workshopBox.getValue()));
            participantRepository.saveAndFlush(participant);

            refreshGrid();
            Notification.show("Workshops aktualisiert");
            dialog.close();
        });

        Button cancel = new Button("Abbrechen", e -> dialog.close());

        HorizontalLayout actions = new HorizontalLayout(save, cancel);

        dialog.add(new VerticalLayout(
                new Span("Teilnehmer: " +
                        participant.getUser().getFirstName() + " " +
                        participant.getUser().getLastName()),
                workshopBox,
                actions
        ));

        dialog.open();
    }

    private String getRoleName(User user) {
        if (user == null) return null;
        if (user.isAdmin()) return Role.ADMIN.name();
        if (user.getCertificateManager() != null) return Role.CERTIFICATE_MANAGER.name();
        if (user.getTrainer() != null) return Role.TRAINER.name();
        if (user.getParticipant() != null) return Role.PARTICIPANT.name();
        return null;
    }

    /* ============================================================
       EXPORT
       ============================================================ */
    private String createCsvDataUri() {

        List<Participant> filtered =
                participantGrid.getListDataView()
                        .getItems()
                        .toList();

        StringBuilder csv = new StringBuilder(
                "Vorname;Nachname;Email;Status;Rolle;Workshops\n"
        );

        filtered.forEach(p -> csv
                .append(p.getUser() != null ? p.getUser().getFirstName() : "")
                .append(";")
                .append(p.getUser() != null ? p.getUser().getLastName() : "")
                .append(";")
                .append(p.getUser() != null ? p.getUser().getEmail() : "")
                .append(";")
                .append(p.getStatus() != null ? p.getStatus().name() : "")
                .append(";")
                .append(getRoleName(p.getUser()) != null
                        ? getRoleName(p.getUser())
                        : "")
                .append(";")
                .append(p.getWorkshop() != null
                        ? p.getWorkshop().stream()
                        .map(Workshop::getTitle)
                        .collect(Collectors.joining(", "))
                        : "")
                .append("\n")
        );

        return "data:text/csv;charset=utf-8," +
                URLEncoder.encode(csv.toString(), StandardCharsets.UTF_8);
    }
}
