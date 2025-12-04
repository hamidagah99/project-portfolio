package de.ateam.veranstaltungsmanagement.views.workshop;

import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.entity.WorkshopFormat;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopService;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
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
import com.vaadin.flow.shared.Registration;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static java.time.ZonedDateTime.*;

public class WorkshopFormatDialog extends Dialog {

    private final WorkshopService workshopService;
    private final Binder<Workshop> binder = new Binder<>(Workshop.class);
    private Workshop workshop;

    // Basic Info Fields
    private TextField titleField;
    private TextArea descriptionField;
    private DatePicker datePickerSimple;
    private DateTimePicker startDateTimePicker;
    private DateTimePicker endDateTimePicker;
    private ComboBox<WorkshopFormat> formatField;
    private TextField locationField;
    private TextField categoryField;

    // Capacity Fields
    private IntegerField maxParticipantsField;
    private IntegerField minParticipantsField;
    private IntegerField workUnitsField;

    // Trainer & Details
    private TextField trainerNamesField;
    private TextField registrationLinkField;

    // Learning Goals
    private TextArea learningGoal1Field;
    private TextArea learningGoal2Field;
    private TextArea learningGoal3Field;

    // Tabs
    private VerticalLayout basicInfoTab;
    private VerticalLayout detailsTab;
    private VerticalLayout goalsTab;

    // Buttons
    private Button saveButton;
    private Button cancelButton;

    public WorkshopFormatDialog(WorkshopService workshopService) {
        this.workshopService = workshopService;

        setWidth("800px");
        setCloseOnEsc(true);
        setCloseOnOutsideClick(false);

        createFormFields();
        createTabs();
        createButtons();

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);

        H3 title = new H3("Workshop bearbeiten");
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
        // Basic Info
        titleField = new TextField("Titel");
        titleField.setRequired(true);
        titleField.setRequiredIndicatorVisible(true);
        titleField.setWidthFull();

        descriptionField = new TextArea("Beschreibung");
        descriptionField.setWidthFull();
        descriptionField.setHeight("150px");

        datePickerSimple = new DatePicker("Datum");
        datePickerSimple.setWidthFull();
        datePickerSimple.setHelperText("Hauptdatum des Workshops");

        startDateTimePicker = new DateTimePicker("Startdatum & Uhrzeit (Optional)");
        startDateTimePicker.setWidthFull();
        startDateTimePicker.setHelperText("Für genaue Zeitplanung");

        endDateTimePicker = new DateTimePicker("Enddatum & Uhrzeit (Optional)");
        endDateTimePicker.setWidthFull();

        datePickerSimple.addValueChangeListener(e -> {
            if (e.getValue() != null && startDateTimePicker.getValue() == null) {
                startDateTimePicker.setValue(e.getValue().atStartOfDay());
            }
        });

        startDateTimePicker.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                datePickerSimple.setValue(e.getValue().toLocalDate());
            }
        });

        formatField = new ComboBox<>("Format");
        formatField.setItems(WorkshopFormat.values());
        formatField.setItemLabelGenerator(WorkshopFormat::getDisplayName);
        formatField.setRequired(true);
        formatField.setWidthFull();

        locationField = new TextField("Ort/Raum");
        locationField.setWidthFull();

        categoryField = new TextField("Kategorie");
        categoryField.setWidthFull();

        maxParticipantsField = new IntegerField("Max. Teilnehmer");
        maxParticipantsField.setMin(1);
        maxParticipantsField.setMax(500);
        maxParticipantsField.setStepButtonsVisible(true);
        maxParticipantsField.setValue(20);
        maxParticipantsField.setWidthFull();

        minParticipantsField = new IntegerField("Min. Teilnehmer");
        minParticipantsField.setMin(0);
        minParticipantsField.setMax(500);
        minParticipantsField.setStepButtonsVisible(true);
        minParticipantsField.setValue(5);
        minParticipantsField.setWidthFull();

        workUnitsField = new IntegerField("Arbeitseinheiten (AE)");
        workUnitsField.setHelperText("1 AE = 45 Minuten");
        workUnitsField.setMin(0);
        workUnitsField.setStepButtonsVisible(true);
        workUnitsField.setWidthFull();

        trainerNamesField = new TextField("Trainer*innen");
        trainerNamesField.setHelperText("Namen durch Komma getrennt");
        trainerNamesField.setWidthFull();

        registrationLinkField = new TextField("Anmeldelink (extern)");
        registrationLinkField.setWidthFull();

        learningGoal1Field = new TextArea("Lernziel 1");
        learningGoal1Field.setWidthFull();
        learningGoal1Field.setHeight("100px");

        learningGoal2Field = new TextArea("Lernziel 2");
        learningGoal2Field.setWidthFull();
        learningGoal2Field.setHeight("100px");

        learningGoal3Field = new TextArea("Lernziel 3");
        learningGoal3Field.setWidthFull();
        learningGoal3Field.setHeight("100px");
    }

    private void createTabs() {
        FormLayout basicForm = new FormLayout();
        basicForm.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        basicForm.add(titleField, 2);
        basicForm.add(descriptionField, 2);
        basicForm.add(datePickerSimple);
        basicForm.add(startDateTimePicker, endDateTimePicker);
        basicForm.add(formatField, locationField);
        basicForm.add(categoryField, 2);

        basicInfoTab = new VerticalLayout(basicForm);
        basicInfoTab.setPadding(false);
        basicInfoTab.setSpacing(false);

        FormLayout detailsForm = new FormLayout();
        detailsForm.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("500px", 2)
        );

        detailsForm.add(maxParticipantsField, minParticipantsField);
        detailsForm.add(workUnitsField);
        detailsForm.add(trainerNamesField, 2);
        detailsForm.add(registrationLinkField, 2);

        detailsTab = new VerticalLayout(detailsForm);
        detailsTab.setPadding(false);
        detailsTab.setSpacing(false);

        goalsTab = new VerticalLayout(
                learningGoal1Field,
                learningGoal2Field,
                learningGoal3Field
        );
        goalsTab.setPadding(false);
        goalsTab.setSpacing(true);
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
        binder.forField(descriptionField).bind(Workshop::getDescription, Workshop::setDescription);
// Für DatePicker (LocalDate ↔ ZonedDateTime)
        binder.forField(datePickerSimple)
                .withConverter(
                        localDate -> localDate != null ? localDate.atStartOfDay(ZoneId.systemDefault()) : null, // LocalDate -> ZonedDateTime
                        zonedDateTime -> zonedDateTime != null ? zonedDateTime.toLocalDate() : null            // ZonedDateTime -> LocalDate
                )
                .bind(Workshop::getDate, Workshop::setDate);

// Für DateTimePicker (LocalDateTime ↔ ZonedDateTime)
        binder.forField(startDateTimePicker)
                .withValidator(start -> start == null || start.atZone(ZoneId.systemDefault()).isAfter(ZonedDateTime.now().minusDays(1)),
                        "Startdatum darf nicht in der Vergangenheit liegen")
                .withConverter(
                        localDateTime -> localDateTime != null ? localDateTime.atZone(ZoneId.systemDefault()) : null,
                        zonedDateTime -> zonedDateTime != null ? zonedDateTime.toLocalDateTime() : null
                )
                .bind(Workshop::getStartDateTime, Workshop::setStartDateTime);

        binder.forField(endDateTimePicker)
                .withValidator(end -> {
                    ZonedDateTime start = startDateTimePicker.getValue() != null ? startDateTimePicker.getValue().atZone(ZoneId.systemDefault()) : null;
                    ZonedDateTime endZoned = end != null ? end.atZone(ZoneId.systemDefault()) : null;
                    return endZoned == null || start == null || endZoned.isAfter(start);
                }, "Enddatum muss nach dem Startdatum liegen")
                .withConverter(
                        localDateTime -> localDateTime != null ? localDateTime.atZone(ZoneId.systemDefault()) : null,
                        zonedDateTime -> zonedDateTime != null ? zonedDateTime.toLocalDateTime() : null
                )
                .bind(Workshop::getEndDateTime, Workshop::setEndDateTime);

        binder.forField(formatField).bind(Workshop::getFormatEnum, Workshop::setFormatEnum);
        binder.forField(locationField).bind(Workshop::getLocation, Workshop::setLocation);
        binder.forField(categoryField).bind(Workshop::getCategory, Workshop::setCategory);
        binder.forField(maxParticipantsField).bind(Workshop::getMaxParticipants, Workshop::setMaxParticipants);
        binder.forField(minParticipantsField).bind(Workshop::getMinParticipants, Workshop::setMinParticipants);
        binder.forField(workUnitsField).bind(Workshop::getWorkUnits, Workshop::setWorkUnits);
        binder.forField(trainerNamesField).bind(Workshop::getTrainerNames, Workshop::setTrainerNames);
        binder.forField(registrationLinkField).bind(Workshop::getRegistrationLink, Workshop::setRegistrationLink);
        binder.forField(learningGoal1Field).bind(Workshop::getLearningGoal1, Workshop::setLearningGoal1);
        binder.forField(learningGoal2Field).bind(Workshop::getLearningGoal2, Workshop::setLearningGoal2);
        binder.forField(learningGoal3Field).bind(Workshop::getLearningGoal3, Workshop::setLearningGoal3);
    }

    public void setWorkshop(Workshop workshop) {
        this.workshop = workshop;
        binder.readBean(workshop);
    }

    private void save() {
        try {
            binder.writeBean(workshop);

            if (workshopService.hasConflictingWorkshop(workshop)) {
                showNotification("Warnung: Möglicher Raumkonflikt erkannt", NotificationVariant.LUMO_WARNING);
            }

            workshopService.save(workshop);
            fireEvent(new SaveEvent(this, workshop));
            close();

        } catch (ValidationException e) {
            showNotification("Bitte überprüfen Sie Ihre Eingaben", NotificationVariant.LUMO_ERROR);
        }
    }

    private void showNotification(String message, NotificationVariant variant) {
        Notification notification = new Notification(message, 3000);
        notification.addThemeVariants(variant);
        notification.setPosition(Notification.Position.TOP_CENTER);
        notification.open();
    }

    public Registration addSaveListener(ComponentEventListener<SaveEvent> listener) {
        return addListener(SaveEvent.class, listener);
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
