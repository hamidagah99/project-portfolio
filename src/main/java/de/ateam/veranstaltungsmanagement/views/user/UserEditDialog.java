package de.ateam.veranstaltungsmanagement.views.user;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.ValidationException;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.enums.Affiliation;
import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

public class UserEditDialog extends Dialog {

    private final UserRepository userRepository;
    private final BeanValidationBinder<User> binder = new BeanValidationBinder<>(User.class);
    private User user;

    // Fields
    private final TextField firstName = new TextField("Vorname");
    private final TextField lastName = new TextField("Nachname");
    private final EmailField email = new EmailField("Email");
    private final PasswordField passwordField = new PasswordField("Neues Passwort (leer lassen für keine Änderung)");
    private final Checkbox admin = new Checkbox("Administrator");
    private final ComboBox<Affiliation> affiliation = new ComboBox<>("Zugehörigkeit", Affiliation.values());

    public UserEditDialog(UserRepository userRepository, User user, Runnable onSave) {
        this.userRepository = userRepository;
        this.user = user;

        setHeaderTitle(user.getEmail() == null ? "Nutzer hinzufügen" : "Nutzer bearbeiten");

        // Tab Setup
        Tab basicTab = new Tab("Allgemein");
        Tab securityTab = new Tab("Sicherheit");
        Tabs tabs = new Tabs(basicTab, securityTab);
        VerticalLayout content = new VerticalLayout();

        FormLayout basicForm = new FormLayout(firstName, lastName, email, affiliation);
        FormLayout securityForm = new FormLayout(passwordField, admin);
        securityForm.setColspan(passwordField, 2);

        tabs.addSelectedChangeListener(e -> {
            content.removeAll();
            content.add(tabs.getSelectedTab().equals(basicTab) ? basicForm : securityForm);
        });
        content.add(basicForm);

        binder.bindInstanceFields(this);
        binder.readBean(user);

        Button save = new Button("Speichern", e -> {
            try {
                binder.writeBean(user);
                // Argon2 Password Hashing
                if (!passwordField.isEmpty()) {
                    Argon2PasswordEncoder encoder = new Argon2PasswordEncoder(16, 32, 1, 60000, 10);
                    user.setArgon2hash(encoder.encode(passwordField.getValue()));
                }
                userRepository.save(user);
                onSave.run();
                close();
                Notification.show("Nutzer gespeichert").addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (ValidationException ex) {
                Notification.show("Bitte prüfen Sie die Eingaben").addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        getFooter().add(new Button("Abbrechen", e -> close()), save);
        add(tabs, content);
    }
}