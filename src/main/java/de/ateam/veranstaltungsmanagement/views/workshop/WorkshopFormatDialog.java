package de.ateam.veranstaltungsmanagement.views.workshop;

import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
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
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import de.ateam.veranstaltungsmanagement.data.entity.Certificate;
import de.ateam.veranstaltungsmanagement.data.entity.Trainer;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.entity.WorkshopType;
import de.ateam.veranstaltungsmanagement.data.enums.WorkshopFormat;
import de.ateam.veranstaltungsmanagement.data.service.CertificateService;
import de.ateam.veranstaltungsmanagement.data.service.TrainerService;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopService;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopTypeService;

public class WorkshopFormatDialog extends Dialog {

    private final WorkshopService workshopService;
    private final WorkshopTypeService workshopTypeService;
    private final CertificateService certificateService;
    private final TrainerService trainerService;

    private final Binder<Workshop> binder = new Binder<>(Workshop.class);
    private Workshop workshop;

    // Basic Info Fields
    private TextField titleField;
    private TextArea descriptionField;
    private ComboBox<WorkshopFormat> formatField;
    private ComboBox<WorkshopType> typeField;
    private TextField categoryField;
    private IntegerField workUnitsField;

    // Capacity Fields
    private IntegerField maxParticipantsField;
    private IntegerField minParticipantsField;

    // Trainer & Details
    private MultiSelectComboBox<Trainer> trainersField;

    private MultiSelectComboBox<Certificate> certificatesField;

    // Learning Goals
    //private MultiSelectComboBox<LearningGoal> learningGoalsField;
    private VerticalLayout goalsTab;
    private TextField learningGoal1;
    private TextField learningGoal2;
    private TextField learningGoal3;

    private TextField registrationLinkField;
    private TextField zoomLinkField;

    // Tabs
    private VerticalLayout basicInfoTab;
    private VerticalLayout detailsTab;

    // Buttons
    private Button saveButton;
    private Button cancelButton;
    public WorkshopFormatDialog(WorkshopService workshopService, WorkshopTypeService workshopTypeService, CertificateService certificateService, TrainerService trainerService) {
        this.workshopService = workshopService;
        this.workshopTypeService = workshopTypeService;
        this.certificateService = certificateService;
        this.trainerService = trainerService;

        setWidth("800px");
        setCloseOnEsc(true);
        setCloseOnOutsideClick(false);

        createFormFields();
        createTabs();
        createButtons();

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);

        H3 title = new H3("Workshop erstellen");
        title.getStyle().set("margin", "0");

        VerticalLayout header = new VerticalLayout(title);
        header.setPadding(true);
        header.setSpacing(false);

        Tabs tabs = new Tabs(
                new Tab("Grunddaten"),
                new Tab("Details"),
                new Tab("Lernziele")
        );
        tabs.setWidthFull();

        VerticalLayout tabContent = new VerticalLayout();
        tabContent.setPadding(true);
        tabContent.setSpacing(true);

        tabs.addSelectedChangeListener(event -> {
            tabContent.removeAll();
            int index = tabs.getSelectedIndex();
            switch (index) {
                case 0 -> tabContent.add(basicInfoTab);
                case 1 -> tabContent.add(detailsTab);
                case 2 -> tabContent.add(goalsTab);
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

        descriptionField = new TextArea("Beschreibung");
        descriptionField.setRequired(true);
        descriptionField.setWidthFull();
        descriptionField.setHeight("150px");

        formatField = new ComboBox<>("Format");
        formatField.setItems(WorkshopFormat.values());
        formatField.setItemLabelGenerator(WorkshopFormat::getLabel);
        formatField.setRequired(true);
        formatField.setWidthFull();

        typeField = new ComboBox<>("Typ");
        typeField.setItems(workshopTypeService.findAll());
        typeField.setItemLabelGenerator(WorkshopType::getTitle);
        typeField.setRequired(true);
        typeField.setWidthFull();

        categoryField = new TextField("Kategorie");
        categoryField.setRequired(true);
        categoryField.setWidthFull();

        minParticipantsField = new IntegerField("Min. Teilnehmer");
        minParticipantsField.setRequired(true);
        minParticipantsField.setMin(1);
        minParticipantsField.setValue(0);
        minParticipantsField.setStepButtonsVisible(true);

        maxParticipantsField = new IntegerField("Max. Teilnehmer");
        maxParticipantsField.setRequired(true);
        maxParticipantsField.setMin(1);
        maxParticipantsField.setValue(0);
        maxParticipantsField.setStepButtonsVisible(true);

        workUnitsField = new IntegerField("Arbeitseinheiten (AE)");
        workUnitsField.setRequired(true);
        workUnitsField.setHelperText("1 AE = 45 Minuten");
        workUnitsField.setMin(1);
        workUnitsField.setValue(0);
        workUnitsField.setStepButtonsVisible(true);

        trainersField = new MultiSelectComboBox<>("Trainer");
        trainersField.setItems(trainerService.findAll());
        trainersField.setItemLabelGenerator(u -> (u.getUser().getFirstName() != null ? u.getUser().getFirstName() : "") + " " + (u.getUser().getLastName() != null ? u.getUser().getLastName() : "") + " (" + u.getUser().getEmail() + ")");
        trainersField.setRequired(true);
        trainersField.setWidthFull();

        registrationLinkField = new TextField("Anmeldelink");
        registrationLinkField.setWidthFull();

        zoomLinkField = new TextField("Zoomlink");
        zoomLinkField.setWidthFull();

        certificatesField = new MultiSelectComboBox<>("Zertifikate");
        certificatesField.setItems(certificateService.findAll());
        certificatesField.setItemLabelGenerator(Certificate::getTitle);
        certificatesField.setRequired(true);
        certificatesField.setWidthFull();
        certificatesField.setHeight("100px");

        learningGoal1 = new TextField("Lernziel 1");
        learningGoal1.setRequired(true);
        learningGoal1.setRequiredIndicatorVisible(true);
        learningGoal1.setPlaceholder("Erstes zentrales Lernziel eingeben...");
        learningGoal1.setWidthFull();

        learningGoal2 = new TextField("Lernziel 2");
        learningGoal2.setPlaceholder("Zweites zentrales Lernziel eingeben...");
        learningGoal2.setWidthFull();

        learningGoal3 = new TextField("Lernziel 3");
        learningGoal3.setPlaceholder("Drittes zentrales Lernziel eingeben...");
        learningGoal3.setWidthFull();
    }




    private void createTabs() {
        FormLayout basicForm = new FormLayout();
        basicForm.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        basicForm.add(titleField, 2);
        basicForm.add(descriptionField, 2);
        basicForm.add(formatField, typeField);
        basicForm.add(categoryField, 2);

        basicInfoTab = new VerticalLayout(basicForm);
        basicInfoTab.setPadding(false);
        basicInfoTab.setSpacing(false);

        FormLayout detailsForm = new FormLayout();
        detailsForm.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        detailsForm.add(minParticipantsField, maxParticipantsField, workUnitsField);

        detailsForm.add(trainersField, 2);
        detailsForm.add(registrationLinkField, zoomLinkField);
        detailsForm.add(certificatesField);
        //detailsForm.add(learningGoalsField);

        detailsTab = new VerticalLayout(detailsForm);
        detailsTab.setPadding(false);
        detailsTab.setSpacing(false);

        FormLayout goalsForm = new FormLayout();
        // Adding the fields so they appear in the new tab
        goalsForm.add(learningGoal1, 2);
        goalsForm.add(learningGoal2, 2);
        goalsForm.add(learningGoal3, 2);

        goalsTab = new VerticalLayout(goalsForm);
        goalsTab.setPadding(true);
    }

    private void createButtons() {
        saveButton = new Button("Speichern");
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> save());

        cancelButton = new Button("Abbrechen");
        cancelButton.addClickListener(e -> close());
    }

    private void configureBinder() {
        binder.forField(titleField).asRequired("Titel ist erforderlich").bind(Workshop::getTitle, Workshop::setTitle);
        binder.forField(descriptionField).asRequired("Beschreibung ist erforderlich").bind(Workshop::getDescription, Workshop::setDescription);
        binder.forField(formatField).asRequired("Format ist erforderlich").bind(Workshop::getFormat, Workshop::setFormat);
        binder.forField(typeField).asRequired("Typ ist erforderlich").bind(Workshop::getWorkshopType, Workshop::setWorkshopType);
        binder.forField(categoryField).asRequired("Kategorie ist erforderlich").bind(Workshop::getCategory, Workshop::setCategory);
        binder.forField(minParticipantsField).asRequired("Minimale Teilnehmerzahl ist erforderlich").bind(Workshop::getMinParticipants, Workshop::setMinParticipants);
        binder.forField(maxParticipantsField).asRequired("Maximale Teilnehmerzahl ist erforderlich").withValidator(integer -> integer >= minParticipantsField.getValue(), "Maximale Teilnehmerzahl muss größer gleich der minimalen Teilnehmerzahl sein").bind(Workshop::getMaxParticipants, Workshop::setMaxParticipants);
        binder.forField(workUnitsField).asRequired("Arbeitseinheiten sind erforderlich").bind(Workshop::getWorkUnits, Workshop::setWorkUnits);
        binder.forField(trainersField).asRequired("Trainer sind erforderlich").bind(Workshop::getTrainers, Workshop::setTrainers);
        binder.forField(registrationLinkField).bind(Workshop::getRegistrationLink, Workshop::setRegistrationLink);
        binder.forField(zoomLinkField).bind(Workshop::getZoomLink, Workshop::setZoomLink);
        //binder.forField(learningGoalsField).asRequired("Lernziele sind erforderlich").bind(Workshop::getLearningGoals, Workshop::setLearningGoals);
        binder.forField(certificatesField).asRequired("Zertifikate sind erforderlich").bind(Workshop::getCertificates, Workshop::setCertificates);

        binder.forField(learningGoal1)
                .asRequired("Lernziel 1 ist ein Pflichtfeld")
                .bind(Workshop::getLearningGoal1, Workshop::setLearningGoal1);

        binder.forField(learningGoal2)
                .bind(Workshop::getLearningGoal2, Workshop::setLearningGoal2);

        binder.forField(learningGoal3)
                .bind(Workshop::getLearningGoal3, Workshop::setLearningGoal3);

    }

    public void setWorkshop(Workshop workshop) {
        this.workshop = workshop;
        binder.readBean(workshop);
    }

    private void save() {
        try {
            binder.writeBean(workshop);

            workshopService.saveWorkshop(workshop);
            fireEvent(new SaveEvent(this, workshop));
            close();

            Notification.show("Workshop wurde gespeichert!", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);

        } catch (ValidationException e) {
            Notification notification = new Notification("Bitte überprüfen Sie Ihre Eingaben", 3000);
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            notification.setPosition(Notification.Position.TOP_CENTER);
            notification.open();
        }
    }

    public void addSaveListener(ComponentEventListener<SaveEvent> listener) {
        addListener(SaveEvent.class, listener);
    }

    public static class SaveEvent extends ComponentEvent<WorkshopFormatDialog> {
        private final Workshop workshop;

        public SaveEvent(WorkshopFormatDialog source, Workshop workshop) {
            super(source, false);
            this.workshop = workshop;
        }

        public Workshop getWorkshop() {
            return workshop;
        }
    }


}
