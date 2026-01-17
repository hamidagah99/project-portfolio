package de.ateam.veranstaltungsmanagement.views.participant;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import de.ateam.veranstaltungsmanagement.data.entity.Participant;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.ParticipantStatus;
import de.ateam.veranstaltungsmanagement.data.enums.Role;
import de.ateam.veranstaltungsmanagement.data.repository.ParticipantRepository;
import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopService;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class ParticipantManagementView extends VerticalLayout {

    private final WorkshopService workshopService;
    private final ParticipantRepository participantRepository;
    private final UserRepository userRepository;

    private final Grid<Participant> participantGrid = new Grid<>(Participant.class, false);

    private TextField nameFilter;
    private ComboBox<Workshop> workshopFilter;
    private ComboBox<String> affiliationFilter;
    private ComboBox<String> roleFilter;
    private Anchor exportAnchor;

    public ParticipantManagementView(WorkshopService workshopService,
                                     ParticipantRepository participantRepository,
                                     UserRepository userRepository) {
        this.workshopService = workshopService;
        this.participantRepository = participantRepository;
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

        Button addBtn = new Button("Teilnehmer hinzufügen", new Icon(VaadinIcon.PLUS));
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        addBtn.addClickListener(e -> openNewParticipantDialog());


        toolbar.add(addBtn);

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
            Button manageBtn = new Button("Workshops verwalten", new Icon(VaadinIcon.EDIT));
            manageBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
            manageBtn.addClickListener(e -> openWorkshopDialog(p));
            return manageBtn;
        }).setHeader("Aktionen").setAutoWidth(true);

        participantGrid.addComponentColumn(p -> {
            String ws = p.getWorkshop() != null
                    ? p.getWorkshop().stream()
                    .map(Workshop::getTitle)
                    .collect(Collectors.joining(", "))
                    : "—";
            return new Span(ws);
        }).setHeader("Workshops");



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


    private void openNewParticipantDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Neuen Teilnehmer registrieren");
        dialog.setWidth("400px");

        // Auswahl-Feld für alle registrierten User (aus app_user)
        ComboBox<User> userComboBox = new ComboBox<>("Benutzer auswählen");

        // Wir zeigen nur User an, die noch nicht in der Teilnehmerliste (Participant-Tabelle) sind
        List<User> allUsers = userRepository.findAll();
        List<Participant> allParticipants = participantRepository.findAll();

        Set<UUID> existingParticipantUuids = allParticipants.stream()
                .map(p -> p.getUser().getUuid())
                .collect(Collectors.toSet());

        List<User> usersToRegister = allUsers.stream()
                .filter(u -> !existingParticipantUuids.contains(u.getUuid()))
                .collect(Collectors.toList());

        userComboBox.setItems(usersToRegister);
        userComboBox.setItemLabelGenerator(u -> u.getFirstName() + " " + u.getLastName() + " (" + u.getEmail() + ")");
        userComboBox.setWidthFull();

        // Buttons für den Dialog
        Button saveBtn = new Button("Anlegen", e -> {
            User selectedUser = userComboBox.getValue();
            if (selectedUser != null) {
                // 1. Participant-Objekt erstellen (Manuelle Zuordnung durch Admin)
                Participant newParticipant = new Participant();
                newParticipant.setUser(selectedUser);
                newParticipant.setStatus(ParticipantStatus.REGISTERED); // Standard-Status setzen
                newParticipant.setWorkshop(new HashSet<>());

                // 2. In der Datenbank speichern
                participantRepository.save(newParticipant);

                Notification.show(selectedUser.getFirstName() + " wurde als Teilnehmer hinzugefügt.");
                refreshGrid(); // Grid aktualisieren, damit der neue Eintrag erscheint
                dialog.close();
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelBtn = new Button("Abbrechen", e -> dialog.close());

        VerticalLayout layout = new VerticalLayout(userComboBox);
        dialog.add(layout);
        dialog.getFooter().add(cancelBtn, saveBtn);

        dialog.open();
    }

    private void openWorkshopDialog(Participant participant) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Workshops für " + participant.getUser().getFirstName() + " " + participant.getUser().getLastName());
        dialog.setWidth("500px");

        // MultiSelectComboBox zur Verwaltung der Workshop-Zugehörigkeit
        MultiSelectComboBox<Workshop> workshopBox = new MultiSelectComboBox<>("Zugeordnete Workshops");

        // Alle verfügbaren Workshops laden
        workshopBox.setItems(workshopService.findAll());
        workshopBox.setItemLabelGenerator(Workshop::getTitle);

        // Die aktuell zugeordneten Workshops des Teilnehmers vorselektieren
        // WICHTIG: Null-Check, falls die Liste leer ist
        Set<Workshop> currentWorkshops = participant.getWorkshop() != null
                ? new HashSet<>(participant.getWorkshop())
                : new HashSet<>();

        workshopBox.setValue(currentWorkshops);

        Button saveBtn = new Button("Speichern", e -> {
            Set<Workshop> selectedWorkshops = workshopBox.getValue();

            // 1. Berechnen, was HINZUGEFÜGT wurde (Selected - Current)
            Set<Workshop> toAdd = new HashSet<>(selectedWorkshops);
            toAdd.removeAll(currentWorkshops);

            // 2. Berechnen, was ENTFERNT wurde (Current - Selected)
            Set<Workshop> toRemove = new HashSet<>(currentWorkshops);
            toRemove.removeAll(selectedWorkshops);

            // 3. Änderungen über den Service durchführen
            // Hinzufügen:
            for (Workshop w : toAdd) {
                // Der Service erwartet UUID und User
                workshopService.addParticipant(w.getUuid(), participant.getUser());
            }

            // Entfernen:
            for (Workshop w : toRemove) {
                // Der Service erwartet UUID und Participant
                workshopService.removeParticipant(w.getUuid(), participant);
            }

            Notification.show("Workshop-Zuordnung erfolgreich aktualisiert");
            refreshGrid(); // Grid aktualisieren
            dialog.close();
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelBtn = new Button("Abbrechen", e -> dialog.close());

        VerticalLayout layout = new VerticalLayout(workshopBox);
        dialog.add(layout);
        dialog.getFooter().add(cancelBtn, saveBtn);


        dialog.open();
    }
}