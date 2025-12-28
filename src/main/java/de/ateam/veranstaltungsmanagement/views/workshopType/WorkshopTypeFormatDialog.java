package de.ateam.veranstaltungsmanagement.views.workshopType;

import de.ateam.veranstaltungsmanagement.data.entity.WorkshopType;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopTypeService;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Hr;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import de.ateam.veranstaltungsmanagement.views.base.Translatable;

public class WorkshopTypeFormatDialog extends Dialog implements Translatable {

    private final WorkshopTypeService workshopTypeService;
    private final Binder<WorkshopType> binder = new Binder<>(WorkshopType.class);
    private WorkshopType workshopType;

    // Basic Info Fields
    private TextField titleField;

    // Tabs
    private VerticalLayout basicInfoTab;

    // Buttons
    private Button saveButton;
    private Button cancelButton;

    public WorkshopTypeFormatDialog(WorkshopTypeService workshopTypeService) {
        this.workshopTypeService = workshopTypeService;

        setWidth("800px");
        setCloseOnEsc(true);
        setCloseOnOutsideClick(false);

        createFormFields();
        createTabs();
        createButtons();

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);

        H3 title = new H3(getTranslation("crate.workshop"));
        title.getStyle().set("margin", "0");

        VerticalLayout header = new VerticalLayout(title);
        header.setPadding(true);
        header.setSpacing(false);

        Tabs tabs = new Tabs(
                new Tab(getTranslation("grunddaten"))
        );
        tabs.setWidthFull();

        VerticalLayout tabContent = new VerticalLayout();
        tabContent.setPadding(true);
        tabContent.setSpacing(true);

        tabs.addSelectedChangeListener(event -> {
            tabContent.removeAll();
            int index = tabs.getSelectedIndex();
            if (index == 0) {
                tabContent.add(basicInfoTab);
            }
        });

        tabContent.add(basicInfoTab); // Default tab

        HorizontalLayout footer = new HorizontalLayout(cancelButton, saveButton);
        footer.setPadding(true);
        footer.setJustifyContentMode(JustifyContentMode.END);
        footer.setWidthFull();

        layout.add(header, new Hr(), tabs, tabContent, new Hr(), footer);
        add(layout);

        configureBinder();
    }

    private void createFormFields() {
        titleField = new TextField("Titel");
        titleField.setRequired(true);
        titleField.setRequiredIndicatorVisible(true);
        titleField.setWidthFull();
    }

    private void createTabs() {
        FormLayout basicForm = new FormLayout();
        basicForm.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        basicForm.add(titleField, 2);

        basicInfoTab = new VerticalLayout(basicForm);
        basicInfoTab.setPadding(false);
        basicInfoTab.setSpacing(false);

        FormLayout detailsForm = new FormLayout();
        detailsForm.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );
    }

    private void createButtons() {
        saveButton = new Button(getTranslation("workshop.button.save"));
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> save());

        cancelButton = new Button(getTranslation("certificate.button.cancel"));
        cancelButton.addClickListener(e -> close());
    }

    private void configureBinder() {
        binder.forField(titleField).asRequired(getTranslation("titel.req")).bind(WorkshopType::getTitle, WorkshopType::setTitle);
    }

    public void setWorkshopType(WorkshopType workshopType) {
        this.workshopType = workshopType;
        binder.readBean(workshopType);
    }

    private void save() {
        try {
            binder.writeBean(workshopType);

            workshopTypeService.saveWorkshopType(workshopType);
            fireEvent(new SaveEvent(this, workshopType));
            close();

            Notification.show(getTranslation("ws.saved"), 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

        } catch (ValidationException e) {
            Notification notification = new Notification(getTranslation("eingabe.uberpeufenn"), 3000);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            notification.setPosition(Notification.Position.TOP_CENTER);
            notification.open();
        }
    }

    public void addSaveListener(ComponentEventListener<SaveEvent> listener) {
        addListener(SaveEvent.class, listener);
    }

    public static class SaveEvent extends ComponentEvent<WorkshopTypeFormatDialog> {
        private final WorkshopType workshopType;

        public SaveEvent(WorkshopTypeFormatDialog source, WorkshopType workshopType) {
            super(source, false);
            this.workshopType = workshopType;
        }

        public WorkshopType getWorkshopType() {
            return workshopType;
        }
    }
}
