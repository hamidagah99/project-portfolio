package de.ateam.veranstaltungsmanagement.views.workshop;

import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import de.ateam.veranstaltungsmanagement.data.entity.Certificate;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.WorkshopStatus;
import de.ateam.veranstaltungsmanagement.data.service.CertificateService;
import de.ateam.veranstaltungsmanagement.data.service.TrainerService;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopTypeService;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;
import jakarta.annotation.security.RolesAllowed;

import java.util.stream.Collectors;

@RolesAllowed("ADMIN")
@Menu(order = 10, icon = "lumo:cog", title = "Workshop-Verwaltung")
@Route(value = "workshop-management", layout = MainLayout.class)
@PageTitle("Workshop Verwaltung")
public class WorkshopManagementView extends VerticalLayout {

    private final WorkshopService workshopService;
    private final WorkshopTypeService workshopTypeService;
    private final CertificateService certificateService;
    private final TrainerService trainerService;

    private Grid<Workshop> grid;
    private TextField searchField;
    private WorkshopFormatDialog formDialog;

    public WorkshopManagementView(WorkshopService workshopService, WorkshopTypeService workshopTypeService, CertificateService certificateService, TrainerService trainerService) {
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
        H2 title = new H2("Workshop Verwaltung");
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
        searchField.setPlaceholder("Workshop suchen...");
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> updateGrid());
        searchField.setWidth("350px");

        // Neuer Workshop Button
        Button newButton = new Button("Neuer Workshop", new Icon(VaadinIcon.PLUS));
        newButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        newButton.addClickListener(e -> openFormDialog(new Workshop()));

        // Toolbar Layout – Suchfeld + Filter in einem HorizontalLayout nebeneinander
        HorizontalLayout filtersLayout = new HorizontalLayout(searchField);
        filtersLayout.setSpacing(true);
        filtersLayout.setAlignItems(Alignment.CENTER);

        // Gesamt-Toolbar
        HorizontalLayout toolbar = new HorizontalLayout(filtersLayout, newButton);
        toolbar.setWidthFull();
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.getStyle().set("flex-wrap", "nowrap"); // kein Umbruch

        return toolbar;
    }

    private Component createGrid() {
        grid = new Grid<>(Workshop.class, false);
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_WRAP_CELL_CONTENT);
        grid.setSelectionMode(Grid.SelectionMode.NONE);

        grid.addColumn(new ComponentRenderer<>(this::createStatusBadge))
                .setHeader("Status")
                .setAutoWidth(true)
                .setSortable(true);

        grid.addColumn(Workshop::getTitle)
                .setHeader("Titel")
                .setSortable(true);

        grid.addColumn(Workshop::getDescription)
                .setHeader("Beschreibung")
                .setSortable(true);

        grid.addColumn(workshop -> workshop.getWorkshopType().getTitle())
                .setHeader("Workshop Typ")
                .setSortable(true);

        grid.addColumn(Workshop::getMinParticipants)
                .setHeader("Minimale Teilnehmer")
                .setSortable(true);

        grid.addColumn(Workshop::getMaxParticipants)
                .setHeader("Maximale Teilnehmer")
                .setSortable(true);

        grid.addColumn(Workshop::getWorkUnits)
                .setHeader("Arbeitseinheiten")
                .setSortable(true);

        grid.addColumn(workshop -> {
            Workshop workshopWithTrainers = workshopService.getWorkshopWithTrainers(workshop.getUuid());
            return workshopWithTrainers.getTrainers().stream().map(u -> (u.getUser().getFirstName() != null ? u.getUser().getFirstName() : "") + " " + (u.getUser().getLastName() != null ? u.getUser().getLastName() : "") + " (" + u.getUser().getEmail() + ")").collect(Collectors.joining(", "));
                })
                .setHeader("Trainer")
                .setSortable(true);

        grid.addColumn(workshop -> {
            Workshop workshopWithCertificates = workshopService.getWorkshopWithCertificates(workshop.getUuid());
            return workshopWithCertificates.getCertificates().stream().map(Certificate::getTitle).collect(Collectors.joining(", "));
        })
                .setHeader("Zertifikate")
                .setSortable(true);

        // Implementierung für /F11/ und /F12/
        grid.addComponentColumn(workshop -> {
            HorizontalLayout actions = new HorizontalLayout();
            actions.setSpacing(true);

            // Button fürs Veröffentlichen /F11/
            Button publishBtn = new Button(new Icon(VaadinIcon.CHECK));
            publishBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_SMALL);
            publishBtn.setTooltipText("Veröffentlichen");
            WorkshopStatus status = workshop.getStatus();
            if (status == null) workshop.setStatus(WorkshopStatus.DRAFT);
            publishBtn.setEnabled(workshop.getStatus() == WorkshopStatus.DRAFT || workshop.getStatus() == WorkshopStatus.ARCHIVED || workshop.getStatus() == WorkshopStatus.CANCELLED);
            publishBtn.addClickListener(e -> publishWorkshop(workshop));

            // Button fürs Zurücknehmen /F12/
            Button cancelBtn = new Button(new Icon(VaadinIcon.CLOSE));
            cancelBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            cancelBtn.setTooltipText("Zurücknehmen");
            cancelBtn.setEnabled(workshop.getStatus() == WorkshopStatus.PUBLISHED);
            cancelBtn.addClickListener(e -> cancelWorkshop(workshop));

            // Button für Duplizieren /F13/
            Button duplicateBtn = new Button(new Icon(VaadinIcon.COPY));
            duplicateBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_SMALL);
            duplicateBtn.setTooltipText("Duplizieren");
            duplicateBtn.addClickListener(e -> duplicateWorkshop(workshop));

            Button editButton = new Button(new Icon(VaadinIcon.EDIT));
            editButton.addThemeVariants(ButtonVariant.LUMO_WARNING, ButtonVariant.LUMO_SMALL);
            editButton.setTooltipText("Bearbeiten");
            editButton.addClickListener(e -> editWorkshop(workshop));

            Button deleteButton = new Button(new Icon(VaadinIcon.TRASH));
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.setTooltipText("Löschen");
            deleteButton.addClickListener(e -> deleteWorkshop(workshop));

            actions.add(publishBtn, cancelBtn, duplicateBtn, editButton, deleteButton);
            return actions;

        })
                .setHeader("Aktionen")
                .setFlexGrow(0)
                .setAutoWidth(true);

        grid.setSizeFull();
        return grid;
    }

    private Component createStatusBadge(Workshop workshop) {
        WorkshopStatus status = workshop.getStatus();
        if (status == null) status = WorkshopStatus.PRESET;

        Span badge = new Span(status.getLabel());
        badge.getElement().getThemeList().add("badge");
        badge.getElement().getThemeList().add(status.getColor());
        return badge;
    }

    private void updateGrid() {
        String searchTerm = searchField.getValue();

        grid.setItems(workshopService.searchWorkshopsByStatus(searchTerm, WorkshopStatus.PRESET));
    }

    private void openFormDialog(Workshop workshop) {
        if (formDialog == null) {
            formDialog = new WorkshopFormatDialog(workshopService, workshopTypeService, certificateService, trainerService);
            formDialog.addSaveListener(e -> updateGrid());
        }
        formDialog.setWorkshop(workshop);
        formDialog.open();
    }

    // /F11/ Workshop veröffentlichen
    private void publishWorkshop(Workshop workshop) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Workshop veröffentlichen");
        dialog.setText("Möchten Sie den Workshop \"" + workshop.getTitle() + "\" wirklich veröffentlichen?");
        dialog.setCancelable(true);
        dialog.setCancelText("Abbrechen");
        dialog.setConfirmText("Veröffentlichen");
        dialog.addConfirmListener(e -> {
            boolean success = workshopService.publishWorkshop(workshop.getUuid());
            if (success) {
                Notification.show("Workshop wurde veröffentlicht!", 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                updateGrid();
            } else {
                Notification.show("Fehler beim Veröffentlichen!", 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        dialog.open();
    }

    // /F12/ Workshop zurücknehmen
    private void cancelWorkshop(Workshop workshop) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Workshop zurücknehmen");
        dialog.setText("Möchten Sie den Workshop \"" + workshop.getTitle() + "\" wirklich zurücknehmen?");
        dialog.setCancelable(true);
        dialog.setCancelText("Abbrechen");
        dialog.setConfirmText("Zurücknehmen");
        dialog.addConfirmListener(e -> {
            boolean success = workshopService.cancelWorkshop(workshop.getUuid());
            if (success) {
                Notification.show("Workshop wurde zurückgenommen!", 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                updateGrid();
            } else {
                Notification.show("Fehler beim Zurücknehmen!", 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        dialog.open();
    }
    // /F13/ Workshop duplizieren
    private void duplicateWorkshop(Workshop originalWorkshop) {

        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Workshop duplizieren");
        dialog.setText("Möchten Sie den Workshop \"" + originalWorkshop.getTitle() + "\" wirklich duplizieren?");
        dialog.setCancelable(true);
        dialog.setCancelText("Abbrechen");
        dialog.setConfirmText("Duplizieren");

        // 2. Confirmation Listener
        dialog.addConfirmListener(e -> {
            try {
                // Aufruf der Backend-Logik
                Workshop duplicated = workshopService.duplicateWorkshop(originalWorkshop);

                if (duplicated != null) {
                    Notification.show("Workshop \"" + duplicated.getTitle() + "\" wurde erfolgreich als Entwurf erstellt.",
                                    5000, Notification.Position.MIDDLE)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    updateGrid(); // Grid aktualisieren, um den neuen Workshop anzuzeigen
                } else {
                    Notification.show("Duplizierung fehlgeschlagen!", 3000, Notification.Position.MIDDLE)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                }
            } catch (Exception ex) {
                Notification.show("Fehler beim Duplizieren des Workshops! " + ex.getMessage(), 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });

        dialog.open();
    }

    private void editWorkshop(Workshop workshop) {
        openFormDialog(workshopService.getWorkshopWithTrainersAndCertificates(workshop.getUuid()));
    }

    private void deleteWorkshop(Workshop workshop) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Workshop löschen?");
        dialog.setText("Möchten Sie den Workshop \"" + workshop.getTitle() + "\" wirklich löschen?");
        dialog.setCancelable(true);
        dialog.setCancelText("Abbrechen");
        dialog.setConfirmText("Löschen");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> {
            workshopService.deleteWorkshop(workshop);
            Notification.show("Workshop wurde gelöscht!", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            updateGrid();
        });
        dialog.open();
    }
}
