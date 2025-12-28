package de.ateam.veranstaltungsmanagement.views.workshop;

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
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import de.ateam.veranstaltungsmanagement.data.entity.TimeSlot;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.service.TimeSlotService;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopService;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Route(value = "workshop-timeslots", layout = MainLayout.class)
@PageTitle("Terminverwaltung | EventFlow")
@RolesAllowed("ADMIN")
public class WorkshopTimeSlotsView extends VerticalLayout implements HasUrlParameter<String> {

    private final TimeSlotService timeSlotService;
    private final WorkshopService workshopService;

    private Grid<TimeSlot> grid;
    private H2 title;
    private Workshop currentWorkshop;
    private TimeSlotDialog timeSlotDialog;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public WorkshopTimeSlotsView(TimeSlotService timeSlotService, WorkshopService workshopService) {
        this.timeSlotService = timeSlotService;
        this.workshopService = workshopService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        title = new H2("Terminverwaltung");
        add(title);

        createToolbar();
        createGrid();
        add(grid);

        // Dialog erstellen
        timeSlotDialog = new TimeSlotDialog(timeSlotService);
        timeSlotDialog.setOnSaveCallback(this::updateGrid);
    }

    @Override
    public void setParameter(BeforeEvent event, String parameter) {
        if (parameter != null && !parameter.isEmpty()) {
            try {
                UUID workshopUuid = UUID.fromString(parameter);
                currentWorkshop = workshopService.getByUuid(workshopUuid);

                if (currentWorkshop != null) {
                    title.setText("Termine: " + currentWorkshop.getTitle());
                    updateGrid();
                } else {
                    title.setText("Workshop nicht gefunden");
                }
            } catch (IllegalArgumentException e) {
                title.setText("Ungültige Workshop-ID");
            }
        }
    }

    private void createToolbar() {
        Button addButton = new Button("Neuer Termin", new Icon(VaadinIcon.PLUS));
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> {
            if (currentWorkshop != null) {
                timeSlotDialog.openForNew(currentWorkshop.getUuid());
            }
        });

        Button backButton = new Button("Zurück zur Übersicht", new Icon(VaadinIcon.ARROW_LEFT));
        backButton.addClickListener(e -> {
            getUI().ifPresent(ui -> ui.navigate("workshop-management"));
        });

        HorizontalLayout toolbar = new HorizontalLayout(backButton, addButton);
        toolbar.setSpacing(true);
        add(toolbar);
    }

    private void createGrid() {
        grid = new Grid<>(TimeSlot.class, false);
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_WRAP_CELL_CONTENT);
        grid.setSizeFull();

        // Spalte: Datum
        grid.addColumn(timeSlot -> {
            if (timeSlot.getStart() != null) {
                return timeSlot.getStart().format(DATE_FORMATTER);
            }
            return "-";
        }).setHeader("Datum").setAutoWidth(true).setSortable(true);

        // Spalte: Uhrzeit
        grid.addColumn(timeSlot -> {
            if (timeSlot.getStart() != null && timeSlot.getEnd() != null) {
                return timeSlot.getStart().format(TIME_FORMATTER) + " - " + timeSlot.getEnd().format(TIME_FORMATTER);
            }
            return "-";
        }).setHeader("Uhrzeit").setAutoWidth(true);

        // Spalte: Dauer
        grid.addColumn(timeSlot -> {
            if (timeSlot.getStart() != null && timeSlot.getEnd() != null) {
                long minutes = java.time.Duration.between(timeSlot.getStart(), timeSlot.getEnd()).toMinutes();
                long hours = minutes / 60;
                long mins = minutes % 60;
                if (hours > 0 && mins > 0) {
                    return hours + "h " + mins + "min";
                } else if (hours > 0) {
                    return hours + "h";
                } else {
                    return mins + "min";
                }
            }
            return "-";
        }).setHeader("Dauer").setAutoWidth(true);

        // Spalte: Raum
        grid.addComponentColumn(timeSlot -> {
            if (timeSlot.getRoom() != null) {
                Span badge = new Span(timeSlot.getRoom().getLabel());
                badge.getElement().getThemeList().add("badge");
                badge.getElement().getThemeList().add("contrast");
                return badge;
            }
            return new Span("-");
        }).setHeader("Raum").setAutoWidth(true);

        // Spalte: Aktionen
        grid.addComponentColumn(this::createActionButtons)
                .setHeader("Aktionen")
                .setAutoWidth(true);
    }

    private HorizontalLayout createActionButtons(TimeSlot timeSlot) {
        HorizontalLayout layout = new HorizontalLayout();
        layout.setSpacing(true);

        // Bearbeiten-Button
        Button editBtn = new Button(new Icon(VaadinIcon.EDIT));
        editBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_WARNING);
        editBtn.setTooltipText("Bearbeiten");
        editBtn.addClickListener(e -> timeSlotDialog.openForEdit(timeSlot));

        // Löschen-Button
        Button deleteBtn = new Button(new Icon(VaadinIcon.TRASH));
        deleteBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
        deleteBtn.setTooltipText("Löschen");
        deleteBtn.addClickListener(e -> confirmDelete(timeSlot));

        layout.add(editBtn, deleteBtn);
        return layout;
    }

    private void confirmDelete(TimeSlot timeSlot) {
        String dateStr = timeSlot.getStart() != null
                ? timeSlot.getStart().format(DATE_FORMATTER) + " " + timeSlot.getStart().format(TIME_FORMATTER)
                : "Unbekannt";

        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Termin löschen?");
        dialog.setText("Möchten Sie den Termin am " + dateStr + " wirklich löschen?");
        dialog.setCancelable(true);
        dialog.setCancelText("Abbrechen");
        dialog.setConfirmText("Löschen");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> {
            boolean success = timeSlotService.deleteTimeSlot(timeSlot.getUuid());
            if (success) {
                Notification.show("Termin gelöscht!", 2000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                updateGrid();
            } else {
                Notification.show("Fehler beim Löschen!", 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        dialog.open();
    }

    private void updateGrid() {
        if (currentWorkshop != null) {
            List<TimeSlot> timeSlots = timeSlotService.getTimeSlotsByWorkshop(currentWorkshop.getUuid());
            grid.setItems(timeSlots);
        }
    }
}