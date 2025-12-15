package de.ateam.veranstaltungsmanagement.views.workshop;

import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.WorkshopStatus;
import de.ateam.veranstaltungsmanagement.data.repository.WorkshopTypeRepository;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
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
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

@Route("workshops-management")
@PageTitle("Workshop Verwaltung | Akademische Personalentwicklung")
public class WorkshopManagementView extends VerticalLayout {

    private final WorkshopService workshopService;
    private final WorkshopTypeRepository workshopTypeRepository;

    private Grid<Workshop> grid;
    private TextField searchField;
    private ComboBox<WorkshopStatus> statusFilter;
    private WorkshopFormatDialog formDialog;

    public WorkshopManagementView(WorkshopService workshopService, WorkshopTypeRepository workshopTypeRepository) {
        this.workshopService = workshopService;
        this.workshopTypeRepository = workshopTypeRepository;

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

        // Status-Filter
        statusFilter = new ComboBox<>();
        statusFilter.setItems(WorkshopStatus.values());
        statusFilter.setItemLabelGenerator(WorkshopStatus::getLabel);
        statusFilter.setPlaceholder("Alle Status");
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> updateGrid());
        statusFilter.setWidth("250px");

        // Neuer Workshop Button
        Button newButton = new Button("Neuer Workshop", new Icon(VaadinIcon.PLUS));
        newButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        newButton.addClickListener(e -> openFormDialog(new Workshop()));

        // Toolbar Layout – Suchfeld + Filter in einem HorizontalLayout nebeneinander
        HorizontalLayout filtersLayout = new HorizontalLayout(searchField, statusFilter);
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
                .setFlexGrow(2)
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
            duplicateBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            duplicateBtn.setTooltipText("Workshop duplizieren");

            duplicateBtn.addClickListener(e -> duplicateWorkshop(workshop));

            actions.add(publishBtn, cancelBtn, duplicateBtn);
            return actions;

        }).setHeader("Aktionen").setAutoWidth(true);

        grid.setSizeFull();
        return grid;
    }

    private Component createStatusBadge(Workshop workshop) {
        WorkshopStatus status = workshop.getStatus();
        if (status == null) status = WorkshopStatus.DRAFT;

        Span badge = new Span(status.getLabel());
        badge.getElement().getThemeList().add("badge");
        badge.getElement().getThemeList().add(status.getColor());
        return badge;
    }

    private void updateGrid() {
        String searchTerm = searchField.getValue();
        WorkshopStatus status = statusFilter.getValue();

        List<Workshop> workshops;

        if (status != null && searchTerm != null && !searchTerm.isEmpty()) {
            workshops = workshopService.searchWorkshopsByStatus(searchTerm, status);
        } else if (status != null) {
            workshops = workshopService.findByStatus(status);
        } else if (searchTerm != null && !searchTerm.isEmpty()) {
            workshops = workshopService.searchWorkshops(searchTerm);
        } else {
            workshops = workshopService.findAll();
        }

        grid.setItems(workshops);
    }

    private void openFormDialog(Workshop workshop) {
        if (formDialog == null) {
            formDialog = new WorkshopFormatDialog(workshopService, workshopTypeRepository);

            // Liste wird hinzugefügt nach speichern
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
}
