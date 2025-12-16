package de.ateam.veranstaltungsmanagement.views.certificate;

import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.router.Menu;
import de.ateam.veranstaltungsmanagement.data.entity.Certificate;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.service.CertificateManagerService;
import de.ateam.veranstaltungsmanagement.data.service.CertificateService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

@Menu(order = 4, icon = "vaadin:scale-unbalance", title = "Zertifikatsverwaltung")
@Route("certificate-management")
@PageTitle("Zertifikats Verwaltung")
public class CertificateManagementView extends VerticalLayout {

    private final CertificateService certificateService;
    private final CertificateManagerService certificateManagerService;

    private Grid<Certificate> grid;
    private TextField searchField;
    private CertificateFormatDialog formDialog;

    public CertificateManagementView(CertificateService certificateService, CertificateManagerService certificateManagerService) {
        this.certificateService = certificateService;
        this.certificateManagerService = certificateManagerService;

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
        H2 title = new H2("Zertifikats Verwaltung");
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
        searchField.setPlaceholder("Zertifikat suchen...");
        searchField.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> updateGrid());
        searchField.setWidth("350px");

        // Neuer Workshop Button
        Button newButton = new Button("Neues Zertifikat", new Icon(VaadinIcon.PLUS));
        newButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        newButton.addClickListener(e -> openFormDialog(new Certificate()));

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
        grid = new Grid<>(Certificate.class, false);
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_WRAP_CELL_CONTENT);
        grid.setSelectionMode(Grid.SelectionMode.NONE);

        grid.addColumn(Certificate::getTitle)
                .setHeader("Titel")
                .setSortable(true);

        grid.addColumn(Certificate::getDescription)
                .setHeader("Beschreibung")
                .setSortable(true);

        grid.addColumn(certificate -> {
            User user = certificate.getCertificateManager().getUser();
            return (user.getFirstName() != null ? user.getFirstName() : "") + " " +
                    (user.getLastName() != null ? user.getLastName() : "") + " (" + user.getEmail() + ")";})
                .setHeader("Zertifikats Manager")
                .setSortable(true);

        grid.addComponentColumn(certificate -> {
            HorizontalLayout actions = new HorizontalLayout();
            actions.setSpacing(true);

            Button editButton = new Button(new Icon(VaadinIcon.EDIT));
            editButton.addThemeVariants(ButtonVariant.LUMO_WARNING, ButtonVariant.LUMO_SMALL);
            editButton.setTooltipText("Bearbeiten");
            editButton.addClickListener(e -> editCertificate(certificate));

            Button deleteButton = new Button(new Icon(VaadinIcon.TRASH));
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteButton.setTooltipText("Löschen");
            deleteButton.addClickListener(e -> deleteWorkshopType(certificate));

            actions.add(editButton, deleteButton);
            return actions;
        })
                .setHeader("Aktionen")
                .setFlexGrow(0)
                .setAutoWidth(true);

        grid.setSizeFull();
        return grid;
    }

    private void updateGrid() {
        String searchTerm = searchField.getValue();

        List<Certificate> certificates;

        if (searchTerm != null && !searchTerm.isEmpty()) {
            certificates = certificateService.searchCertificates(searchTerm);
        } else {
            certificates = certificateService.findAll();
        }

        grid.setItems(certificates);
    }

    private void openFormDialog(Certificate workshop) {
        if (formDialog == null) {
            formDialog = new CertificateFormatDialog(certificateService, certificateManagerService);

            formDialog.addSaveListener(e -> updateGrid());
        }
        formDialog.setCertificate(workshop);
        formDialog.open();
    }

    private void editCertificate(Certificate certificate) {
        openFormDialog(certificate);
    }

    private void deleteWorkshopType(Certificate certificate) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Workshop Typ löschen?");
        dialog.setText("Möchten Sie den Workshop Typ \"" + certificate.getTitle() + "\" wirklich löschen?");
        dialog.setCancelable(true);
        dialog.setCancelText("Abbrechen");
        dialog.setConfirmText("Löschen");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> {
            certificateService.deleteWorkshopType(certificate);
            Notification.show("Workshop Typ wurde gelöscht!", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            updateGrid();
        });
        dialog.open();
    }
}
