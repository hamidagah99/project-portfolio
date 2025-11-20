package de.ateam.veranstaltungsmanagement.views.auth;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import de.ateam.veranstaltungsmanagement.data.entity.Affiliation;
import de.ateam.veranstaltungsmanagement.data.entity.Role;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;



@Route("auth/register")
@PageTitle("Register")
public class RegisterView extends VerticalLayout {
    public RegisterView(AuthService authService) {
        setId("registerView");

        this.setSizeFull();
        this.setJustifyContentMode(JustifyContentMode.CENTER);
        this.setAlignItems(FlexComponent.Alignment.CENTER);

        Div box = new Div();
        box.setText("Register");
        box.getStyle().set("padding", "20px");
        box.getStyle().set("background", "#f0f0f0");
        box.getStyle().set("border-radius", "8px");

        this.add(box);

        TextField title = new TextField("Title");

        TextField firstName = new TextField("First name");
        firstName.setRequiredIndicatorVisible(true);

        TextField lastName = new TextField("Last name");
        lastName.setRequiredIndicatorVisible(true);

        EmailField email = new EmailField("Email address");
        email.setRequiredIndicatorVisible(true);

        TextField phone = new TextField("Phone number");
        phone.setPattern("^[+]?[\\(]?[0-9]{3}[\\)]?[\\-]?[0-9]{3}[\\-]?[0-9]{4,6}$");
        phone.setAllowedCharPattern("[0-9()+-]");
        phone.setMinLength(5);
        phone.setMaxLength(18);
        phone.setI18n(new TextField.TextFieldI18n()
                .setRequiredErrorMessage("Field is required")
                .setMinLengthErrorMessage("Minimum length is 5 characters")
                .setMaxLengthErrorMessage("Maximum length is 18 characters")
                .setPatternErrorMessage("Invalid phone number format"));

        PasswordField password = new PasswordField("Password");
        password.setRequiredIndicatorVisible(true);

        PasswordField confirmPassword = new PasswordField("Confirm password");
        confirmPassword.setRequiredIndicatorVisible(true);

        ComboBox<Affiliation> affiliation = new ComboBox<>("Affiliation");
        affiliation.setRequiredIndicatorVisible(true);
        affiliation.setItems(Affiliation.values());
        affiliation.setItemLabelGenerator(Affiliation::getLabel);

        TextField company = new TextField("Company");

        ComboBox<Role> role = new ComboBox<>("Role");
        role.setRequiredIndicatorVisible(true);
        role.setItems(Role.values());
        role.setItemLabelGenerator(Role::getLabel);

        Button submitButton = new Button("Register", event -> {
            try {
                authService.register(email.getValue(), password.getValue());
                UI.getCurrent().navigate("home");
            } catch (AuthService.AuthException e) {
                Notification.show("Wrong credentials.");
            }
        });

        FormLayout registerForm = new FormLayout();
        registerForm.addFormRow(title);
        registerForm.addFormRow(firstName, lastName);
        registerForm.addFormRow(email, phone);
        registerForm.addFormRow(affiliation, company);
        registerForm.addFormRow(role);
        registerForm.addFormRow(password, confirmPassword);
        registerForm.addFormRow(submitButton);
        registerForm.setAutoResponsive(true);

        box.add(registerForm);
    }
}
