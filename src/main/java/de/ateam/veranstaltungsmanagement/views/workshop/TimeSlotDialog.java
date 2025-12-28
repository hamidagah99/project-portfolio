package de.ateam.veranstaltungsmanagement.views.workshop;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import de.ateam.veranstaltungsmanagement.data.entity.TimeSlot;
import de.ateam.veranstaltungsmanagement.data.enums.Room;
import de.ateam.veranstaltungsmanagement.data.service.TimeSlotService;

import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Locale;
import java.util.UUID;

public class TimeSlotDialog extends Dialog {

    private final TimeSlotService timeSlotService;
    private UUID workshopUuid;
    private TimeSlot currentTimeSlot;
    private boolean isEditMode = false;

    private DateTimePicker startPicker;
    private DateTimePicker endPicker;
    private ComboBox<Room> roomComboBox;

    private Runnable onSaveCallback;

    public TimeSlotDialog(TimeSlotService timeSlotService) {
        this.timeSlotService = timeSlotService;

        setHeaderTitle("Termin hinzufügen");
        setModal(true);
        setCloseOnOutsideClick(false);
        setWidth("500px");

        createForm();
        createButtons();
    }

    private void createForm() {
        FormLayout formLayout = new FormLayout();

        // Start-Datum/Zeit
        startPicker = new DateTimePicker("Start");
        startPicker.setLocale(Locale.GERMANY);
        startPicker.setStep(Duration.ofMinutes(15));
        startPicker.setRequiredIndicatorVisible(true);

        // End-Datum/Zeit
        endPicker = new DateTimePicker("Ende");
        endPicker.setLocale(Locale.GERMANY);
        endPicker.setStep(Duration.ofMinutes(15));
        endPicker.setRequiredIndicatorVisible(true);

        // Automatisch Ende setzen wenn Start geändert wird (2 Stunden später)
        startPicker.addValueChangeListener(e -> {
            if (e.getValue() != null && endPicker.getValue() == null) {
                endPicker.setValue(e.getValue().plusHours(2));
            }
        });

        // Raum-Auswahl
        roomComboBox = new ComboBox<>("Raum");
        roomComboBox.setItems(Room.values());
        roomComboBox.setItemLabelGenerator(Room::getLabel);
        roomComboBox.setRequiredIndicatorVisible(true);

        formLayout.add(startPicker, endPicker, roomComboBox);
        formLayout.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        add(formLayout);
    }

    private void createButtons() {
        Button saveButton = new Button("Speichern", e -> save());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Abbrechen", e -> close());

        HorizontalLayout buttonLayout = new HorizontalLayout(cancelButton, saveButton);
        getFooter().add(buttonLayout);
    }

    private void save() {
        // Validierung
        if (startPicker.getValue() == null) {
            Notification.show("Bitte Startzeit angeben!", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        if (endPicker.getValue() == null) {
            Notification.show("Bitte Endzeit angeben!", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        if (roomComboBox.getValue() == null) {
            Notification.show("Bitte Raum auswählen!", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        if (endPicker.getValue().isBefore(startPicker.getValue()) ||
                endPicker.getValue().isEqual(startPicker.getValue())) {
            Notification.show("Ende muss nach Start liegen!", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        ZonedDateTime start = startPicker.getValue().atZone(ZoneId.systemDefault());
        ZonedDateTime end = endPicker.getValue().atZone(ZoneId.systemDefault());
        Room room = roomComboBox.getValue();

        // Raumkonflikt prüfen
        UUID excludeUuid = isEditMode ? currentTimeSlot.getUuid() : null;
        if (timeSlotService.hasRoomConflict(room, start, end, excludeUuid)) {
            Notification.show("Raumkonflikt! Der Raum ist zu dieser Zeit bereits belegt.",
                            4000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        // Speichern
        if (isEditMode) {
            boolean success = timeSlotService.updateTimeSlot(currentTimeSlot.getUuid(), start, end, room);
            if (success) {
                Notification.show("Termin aktualisiert!", 2000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            }
        } else {
            TimeSlot newTimeSlot = timeSlotService.addTimeSlot(workshopUuid, start, end, room);
            if (newTimeSlot != null) {
                Notification.show("Termin hinzugefügt!", 2000, Notification.Position.BOTTOM_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            }
        }

        if (onSaveCallback != null) {
            onSaveCallback.run();
        }

        close();
    }

    // Für neuen Termin
    public void openForNew(UUID workshopUuid) {
        this.workshopUuid = workshopUuid;
        this.currentTimeSlot = null;
        this.isEditMode = false;

        setHeaderTitle("Termin hinzufügen");
        clearForm();
        open();
    }

    // Für Bearbeiten
    public void openForEdit(TimeSlot timeSlot) {
        this.currentTimeSlot = timeSlot;
        this.workshopUuid = timeSlot.getWorkshop().getUuid();
        this.isEditMode = true;

        setHeaderTitle("Termin bearbeiten");
        fillForm(timeSlot);
        open();
    }

    private void clearForm() {
        startPicker.clear();
        endPicker.clear();
        roomComboBox.clear();
    }

    private void fillForm(TimeSlot timeSlot) {
        if (timeSlot.getStart() != null) {
            startPicker.setValue(timeSlot.getStart().toLocalDateTime());
        }
        if (timeSlot.getEnd() != null) {
            endPicker.setValue(timeSlot.getEnd().toLocalDateTime());
        }
        roomComboBox.setValue(timeSlot.getRoom());
    }

    public void setOnSaveCallback(Runnable callback) {
        this.onSaveCallback = callback;
    }
}