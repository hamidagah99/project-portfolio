package de.ateam.veranstaltungsmanagement.views.certificate;

import de.ateam.veranstaltungsmanagement.data.entity.Certificate;
import de.ateam.veranstaltungsmanagement.data.entity.CertificateManager;
import de.ateam.veranstaltungsmanagement.data.service.CertificateManagerService;
import de.ateam.veranstaltungsmanagement.data.service.CertificateService;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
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
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import de.ateam.veranstaltungsmanagement.views.base.Translatable;

import java.util.ArrayList;
import java.util.List;

public class CertificateFormatDialog extends Dialog implements Translatable {

    private final CertificateService certificateService;
    private final CertificateManagerService certificateManagerService;
    private final Binder<Certificate> binder = new Binder<>(Certificate.class);
    private Certificate certificate;

    // Basic Info Fields
    private TextField titleField;
    private TextArea descriptionField;
    private ComboBox<CertificateManager> certificateManagerField;

    // Tabs
    private VerticalLayout basicInfoTab;

    // Buttons
    private Button saveButton;
    private Button cancelButton;

    public CertificateFormatDialog(CertificateService certificateService, CertificateManagerService certificateManagerService) {
        this.certificateService = certificateService;
        this.certificateManagerService = certificateManagerService;

        setWidth("800px");
        setCloseOnEsc(true);
        setCloseOnOutsideClick(false);

        createFormFields();
        createTabs();
        createButtons();

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);

        H3 title = new H3(getTranslation("certificate.dialog.title"));
        title.getStyle().set("margin", "0");

        VerticalLayout header = new VerticalLayout(title);
        header.setPadding(true);
        header.setSpacing(false);

        Tabs tabs = new Tabs(
                new Tab(getTranslation("certificate.tab.basic"))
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
        titleField = new TextField(getTranslation("certificate.field.title"));
        titleField.setRequired(true);
        titleField.setRequiredIndicatorVisible(true);
        titleField.setWidthFull();

        descriptionField = new TextArea(getTranslation("certificate.field.description"));
        descriptionField.setRequired(true);
        descriptionField.setWidthFull();
        descriptionField.setHeight("150px");

        List<CertificateManager> availableUsers = new ArrayList<>(certificateManagerService.findAll());

        certificateManagerField = new ComboBox<>(getTranslation("certificate.field.manager"));
        certificateManagerField.setItems(availableUsers);
        certificateManagerField.setItemLabelGenerator(u -> (u.getUser().getFirstName() != null ? u.getUser().getFirstName() : "") + " " + (u.getUser().getLastName() != null ? u.getUser().getLastName() : "") + " (" + u.getUser().getEmail() + ")");
        certificateManagerField.setRequired(true);
        certificateManagerField.setWidthFull();
    }

    private void createTabs() {
        FormLayout basicForm = new FormLayout();
        basicForm.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        basicForm.add(titleField, 2);
        basicForm.add(descriptionField, 2);
        basicForm.add(certificateManagerField);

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
        saveButton = new Button(getTranslation("certificate.button.save"));
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> save());

        cancelButton = new Button(getTranslation("certificate.button.cancel"));
        cancelButton.addClickListener(e -> close());
    }

    private void configureBinder() {
        binder.forField(titleField).asRequired(getTranslation("certificate.error.title")).bind(Certificate::getTitle, Certificate::setTitle);
        binder.forField(descriptionField).asRequired(getTranslation("certificate.error.description")).bind(Certificate::getDescription, Certificate::setDescription);
        binder.forField(certificateManagerField).asRequired(getTranslation("certificate.error.manager")).bind(Certificate::getCertificateManager, Certificate::setCertificateManager);
    }

    public void setCertificate(Certificate certificate) {
        this.certificate = certificate;
        binder.readBean(certificate);
    }

    private void save() {
        try {
            binder.writeBean(certificate);

            certificateService.saveCertificate(certificate);
            fireEvent(new SaveEvent(this, certificate));
            close();

            Notification.show(getTranslation("certificate.notification.success"), 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

        } catch (ValidationException e) {
            Notification notification = new Notification(getTranslation("certificate.notification.error"), 3000);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            notification.setPosition(Notification.Position.TOP_CENTER);
            notification.open();
        }
    }

    public void addSaveListener(ComponentEventListener<SaveEvent> listener) {
        addListener(SaveEvent.class, listener);
    }

    public static class SaveEvent extends ComponentEvent<CertificateFormatDialog> {
        private final Certificate certificate;

        public SaveEvent(CertificateFormatDialog source, Certificate certificate) {
            super(source, false);
            this.certificate = certificate;
        }

        public Certificate getCertificate() {
            return certificate;
        }
    }
}