package de.ateam.veranstaltungsmanagement.views.workshop;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import de.ateam.veranstaltungsmanagement.data.entity.Certificate;
import de.ateam.veranstaltungsmanagement.data.entity.TimeSlot;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.WorkshopStatus;
import de.ateam.veranstaltungsmanagement.data.service.CertificateService;
import de.ateam.veranstaltungsmanagement.data.service.TrainerService;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopService;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopTypeService;
import de.ateam.veranstaltungsmanagement.views.base.BaseView;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;

import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Route(value = "event-management", layout = MainLayout.class)
@RolesAllowed({"ADMIN", "CERTIFICATE_COORDINATOR"})
@PageTitle("Event-Verwaltung")

public class EventManagementView extends BaseView {

    private final WorkshopService workshopService;
    private final WorkshopTypeService workshopTypeService;
    private final CertificateService certificateService;
    private final TrainerService trainerService;

    private Grid<Workshop> grid;
    private TextField searchField;
    private WorkshopFormatDialog formDialog;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public EventManagementView(WorkshopService workshopService, WorkshopTypeService workshopTypeService,
                               CertificateService certificateService, TrainerService trainerService) {
        this.workshopService = workshopService;
        this.workshopTypeService = workshopTypeService;
        this.certificateService = certificateService;
        this.trainerService = trainerService;

        setSizeFull();
        setPadding(true);

        add(
                createHeader(),
                createToolbar(),
                createGrid()
        );

        updateGrid();
    }

    private Component createHeader() {
        H2 title = new H2("Event-Verwaltung");
        title.getStyle().set("margin", "0").set("color", "var(--lumo-primary-text-color)");

        HorizontalLayout header = new HorizontalLayout(title);
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);
        header.getStyle()
                .set("padding", "var(--lumo-space-m)")
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border-radius", "var(--lumo-border-radius-m)");

        return header;
    }

    private Component createToolbar() {
        // Suchfeld
        searchField = new TextField();
        searchField.setPlaceholder("Events durchsuchen...");
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> updateGrid());
        searchField.setWidth("350px");

        // Toolbar Layout
        HorizontalLayout toolbar = new HorizontalLayout(searchField);
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.CENTER);

        return toolbar;
    }

    private Component createGrid() {
        grid = new Grid<>(Workshop.class, false);
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_WRAP_CELL_CONTENT);
        grid.setSelectionMode(Grid.SelectionMode.NONE);

        // Status-Badge
        grid.addColumn(new ComponentRenderer<>(this::createStatusBadge))
                .setHeader("Status")
                .setAutoWidth(true)
                .setSortable(true);

        // Titel
        grid.addColumn(Workshop::getTitle)
                .setHeader("Titel")
                .setSortable(true);

        // Beschreibung
        grid.addColumn(Workshop::getDescription)
                .setHeader("Beschreibung")
                .setSortable(true);

        // Workshop-Typ
        grid.addColumn(workshop -> workshop.getWorkshopType() != null ?
                        workshop.getWorkshopType().getTitle() : "-")
                .setHeader("Typ")
                .setSortable(true);

        // TimeSlots anzeigen
        grid.addColumn(workshop -> {
                    if (workshop.getTimeSlots() == null || workshop.getTimeSlots().isEmpty()) {
                        return "Keine Termine";
                    }
                    return workshop.getTimeSlots().stream()
                            .map(ts -> ts.getStart() != null ? ts.getStart().format(DATE_FORMATTER) : "-")
                            .collect(Collectors.joining(", "));
                })
                .setHeader("Termine")
                .setAutoWidth(true);

        // Teilnehmer-Anzahl
        grid.addColumn(workshop -> {
                    Workshop ws = workshopService.getWorkshopWithParticipants(workshop.getUuid());
                    int current = ws.getParticipants() != null ? ws.getParticipants().size() : 0;
                    int max = workshop.getMaxParticipants();
                    return current + " / " + max;
                })
                .setHeader("Teilnehmer")
                .setAutoWidth(true);

        // Trainer
        grid.addColumn(workshop -> {
                    Workshop workshopWithTrainers = workshopService.getWorkshopWithTrainers(workshop.getUuid());
                    return workshopWithTrainers.getTrainers().stream()
                            .map(t -> t.getUser().getFirstName() + " " + t.getUser().getLastName())
                            .collect(Collectors.joining(", "));
                })
                .setHeader("Trainer")
                .setSortable(true);

        // Zertifikate
        grid.addColumn(workshop -> {
                    Workshop workshopWithCertificates = workshopService.getWorkshopWithCertificates(workshop.getUuid());
                    return workshopWithCertificates.getCertificates().stream()
                            .map(Certificate::getTitle)
                            .collect(Collectors.joining(", "));
                })
                .setHeader("Zertifikate")
                .setSortable(true);

        // Aktions-Buttons
        grid.addComponentColumn(this::createActionButtons)
                .setHeader("Aktionen")
                .setFlexGrow(0)
                .setAutoWidth(true);

        grid.setSizeFull();
        return grid;
    }

    private Component createStatusBadge(Workshop workshop) {
        WorkshopStatus status = workshop.getStatus();
        if (status == null) status = WorkshopStatus.PUBLISHED;

        Span badge = new Span(status.getLabel());
        badge.getElement().getThemeList().add("badge");
        badge.getElement().getThemeList().add(status.getColor());
        return badge;
    }

    private Component createActionButtons(Workshop workshop) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);

        // Button für Termine verwalten
        Button timeSlotsBtn = new Button(new Icon(VaadinIcon.CALENDAR_CLOCK));
        timeSlotsBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
        timeSlotsBtn.setTooltipText("Termine verwalten");
        timeSlotsBtn.addClickListener(e -> {
            getUI().ifPresent(ui -> ui.navigate("workshop-timeslots/" + workshop.getUuid().toString()));
        });

        // Button für Teilnehmer verwalten
        Button participantsBtn = new Button(new Icon(VaadinIcon.USERS));
        participantsBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
        participantsBtn.setTooltipText("Teilnehmer verwalten");
        participantsBtn.addClickListener(e -> {
            getUI().ifPresent(ui -> ui.navigate("workshop-participants/" + workshop.getUuid().toString()));
        });

        // Button für Bearbeiten
        Button editButton = new Button(new Icon(VaadinIcon.EDIT));
        editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
        editButton.setTooltipText("Bearbeiten");
        editButton.addClickListener(e -> openFormDialog(
                workshopService.getWorkshopWithTrainersAndCertificates(workshop.getUuid())));

        // Button für Absagen (nur wenn PUBLISHED)
        Button cancelBtn = new Button(new Icon(VaadinIcon.CLOSE));
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
        cancelBtn.setTooltipText("Event absagen");
        cancelBtn.setEnabled(workshop.getStatus() == WorkshopStatus.PUBLISHED);
        cancelBtn.addClickListener(e -> cancelEvent(workshop));

        // Button für Archivieren
        Button archiveBtn = new Button(new Icon(VaadinIcon.ARCHIVE));
        archiveBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
        archiveBtn.setTooltipText("Archivieren");
        archiveBtn.setEnabled(workshop.getStatus() == WorkshopStatus.PUBLISHED ||
                workshop.getStatus() == WorkshopStatus.CANCELLED);
        archiveBtn.addClickListener(e -> archiveEvent(workshop));

        actions.add(editButton, cancelBtn, archiveBtn);
        return actions;
    }

    private void updateGrid() {
        String searchTerm = searchField.getValue();
        grid.setItems(workshopService.searchEventWorkshops(searchTerm));
    }

    private void openFormDialog(Workshop workshop) {
        if (formDialog == null) {
            formDialog = new WorkshopFormatDialog(workshopService, workshopTypeService,
                    certificateService, trainerService);
            formDialog.addSaveListener(e -> updateGrid());
        }
        formDialog.setWorkshop(workshop);
        formDialog.open();
    }

    private void cancelEvent(Workshop workshop) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Event absagen");
        dialog.setText("Möchten Sie das Event \"" + workshop.getTitle() + "\" wirklich absagen?");
        dialog.setCancelable(true);
        dialog.setCancelText("Abbrechen");
        dialog.setConfirmText("Absagen");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> {
            boolean success = workshopService.cancelWorkshop(workshop.getUuid());
            if (success) {
                Notification.show("Event wurde abgesagt", 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                updateGrid();
            } else {
                Notification.show("Fehler beim Absagen", 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        dialog.open();
    }

    private void archiveEvent(Workshop workshop) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Event archivieren");
        dialog.setText("Möchten Sie das Event \"" + workshop.getTitle() + "\" archivieren?");
        dialog.setCancelable(true);
        dialog.setCancelText("Abbrechen");
        dialog.setConfirmText("Archivieren");
        dialog.addConfirmListener(e -> {
            workshop.setStatus(WorkshopStatus.ARCHIVED);
            workshopService.saveWorkshop(workshop);
            Notification.show("Event wurde archiviert", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            updateGrid();
        });
        dialog.open();
    }
}