package de.ateam.veranstaltungsmanagement.views.workshopType;

import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.router.Menu;
import de.ateam.veranstaltungsmanagement.data.entity.WorkshopType;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopTypeService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import de.ateam.veranstaltungsmanagement.data.entity.WorkshopType;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopTypeService;
import de.ateam.veranstaltungsmanagement.views.base.BaseView;

import java.util.List;

@Menu(order = 6, icon = "vaadin:cogs", title = "Workshop Typ Verwaltung")
@Route("workshop-type-management")
@PageTitle("workshoptype.view.title")
public class WorkshopTypeManagementView extends BaseView {

    private final WorkshopTypeService workshopTypeService;

    private Grid<WorkshopType> grid;
    private TextField searchField;
    private WorkshopTypeFormatDialog formDialog;

    public WorkshopTypeManagementView(WorkshopTypeService workshopTypeService) {
        this.workshopTypeService = workshopTypeService;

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
        H2 title = new H2(getTranslation("workshoptype.view.title"));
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
        searchField.setPlaceholder(getTranslation("workshoptype.search.placeholder"));
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> updateGrid());
        searchField.setWidth("350px");

        // Neuer Workshop Type Button
        Button newButton = new Button(getTranslation("workshoptype.button.new"), new Icon(VaadinIcon.PLUS));
        newButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        newButton.addClickListener(e -> openFormDialog(new WorkshopType()));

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
        grid = new Grid<>(WorkshopType.class, false);
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_WRAP_CELL_CONTENT);
        grid.setSelectionMode(Grid.SelectionMode.NONE);

        grid.addColumn(WorkshopType::getTitle)
                .setHeader("Titel")
                .setFlexGrow(2)
                .setSortable(true);

        grid.addComponentColumn(workshopType -> {
                    HorizontalLayout actions = new HorizontalLayout();
                    actions.setSpacing(true);

                    Button editButton = new Button(new Icon(VaadinIcon.EDIT));
                    editButton.addThemeVariants(ButtonVariant.LUMO_WARNING, ButtonVariant.LUMO_SMALL);
                    editButton.setTooltipText(getTranslation("certificate.tooltip.edit"));
                    editButton.addClickListener(e -> editWorkshopType(workshopType));

                    Button deleteButton = new Button(new Icon(VaadinIcon.TRASH));
                    deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
                    deleteButton.setTooltipText(getTranslation("del"));
                    deleteButton.addClickListener(e -> deleteWorkshopType(workshopType));

                    actions.add(editButton, deleteButton);
                    return actions;
                })
                .setHeader(getTranslation("workshoptype.grid.actions"))
                .setFlexGrow(0)
                .setAutoWidth(true);

        grid.setSizeFull();
        return grid;
    }

    private void updateGrid() {
        String searchTerm = searchField.getValue();

        List<WorkshopType> workshopTypes;

        if (searchTerm != null && !searchTerm.isEmpty()) {
            workshopTypes = workshopTypeService.searchWorkshopTypes(searchTerm);
        } else {
            workshopTypes = workshopTypeService.findAll();
        }

        grid.setItems(workshopTypes);
    }

    private void openFormDialog(WorkshopType workshopType) {
        if (formDialog == null) {
            formDialog = new WorkshopTypeFormatDialog(workshopTypeService);

            formDialog.addSaveListener(e -> updateGrid());
        }
        formDialog.setWorkshopType(workshopType);
        formDialog.open();
    }

    private void editWorkshopType(WorkshopType workshopType) {
        openFormDialog(workshopType);
    }

    private void deleteWorkshopType(WorkshopType workshopType) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader(getTranslation("workshoptype.dialog.delete.header"));
        dialog.setText(getTranslation("workshoptype.dialog.delete.text", workshopType.getTitle()));
        dialog.setCancelable(true);
        dialog.setCancelText(getTranslation("cancel"));
        dialog.setConfirmText(getTranslation("delete"));
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> {
            workshopTypeService.deleteWorkshopType(workshopType);
            Notification.show(getTranslation("workshoptype.notification.deleted"), 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            updateGrid();
        });
        dialog.open();
    }
}
