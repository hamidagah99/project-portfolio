package de.ateam.veranstaltungsmanagement.views.auth;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.validator.EmailValidator;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;



@Route(value = "auth/login")
@PageTitle("Login")
public class LoginView extends VerticalLayout {
    public LoginView(AuthService authService) {
        setId("loginView");

        this.setSizeFull();
        this.setJustifyContentMode(JustifyContentMode.CENTER);
        this.setAlignItems(FlexComponent.Alignment.CENTER);

        Div box = new Div();
        box.setText("Login");
        box.getStyle().set("padding", "20px");
        box.getStyle().set("background", "#f0f0f0");
        box.getStyle().set("border-radius", "8px");

        this.add(box);

        EmailField email = new EmailField("Email address");
        email.setRequired(true);

        PasswordField password = new PasswordField("Password");
        password.setRequired(true);

        Span error = new Span("Wrong username or password");
        error.getStyle().set("color", "var(--lumo-error-text-color)");
        error.setVisible(false);

        Binder<User> binder = new Binder<>(User.class);

        binder.forField(email)
                .asRequired("Email is required")
                .withValidator(new EmailValidator("Invalid email format"))
                .bind(User::getEmail, User::setEmail);

        binder.forField(password)
                .asRequired("Password is required");

        Button submitButton = new Button("Login", event -> {
            if (binder.validate().isOk()) {
                try {
                    authService.authenticate(email.getValue(), password.getValue());
                    UI.getCurrent().navigate("home");
                } catch (AuthService.AuthException e) {
                    error.setVisible(true);
                }
            }
        });

        FormLayout registerForm = new FormLayout();
        registerForm.addFormRow(email, password);
        registerForm.addFormRow(error);
        registerForm.addFormRow(submitButton);

        registerForm.setAutoResponsive(true);

        box.add(registerForm);
    }
}
