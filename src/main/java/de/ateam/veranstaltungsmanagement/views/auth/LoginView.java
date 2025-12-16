package de.ateam.veranstaltungsmanagement.views.auth;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;
import de.ateam.veranstaltungsmanagement.data.service.PasswordResetService;

@Menu(order = 11, icon = "vaadin:play-circle", title = "Login")
@Route(value = "auth/login")
@PageTitle("Login")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthService authService;

    public LoginView(AuthService authService, PasswordResetService resetService) {
        setId("loginView");

        this.authService = authService;

        this.setSizeFull();
        this.setJustifyContentMode(JustifyContentMode.CENTER);
        this.setAlignItems(FlexComponent.Alignment.CENTER);

        Div box = new Div();
        box.setText("Login");
        box.getStyle().set("padding", "20px");
        box.getStyle().set("background", "#f0f0f0");
        box.getStyle().set("border-radius", "8px");

        this.add(box);

        TextField email = new TextField("Email address");
        email.setRequired(true);

        PasswordField password = new PasswordField("Password");
        password.setRequired(true);

        Span error = new Span("Wrong username or password");
        error.getStyle().set("color", "var(--lumo-error-text-color)");
        error.setVisible(false);

        Binder<User> binderLogin = new Binder<>(User.class);

        binderLogin.forField(email)
                .withValidator(mail -> mail != null && mail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"), "Invalid email address")
                .bind(User::getEmail, User::setEmail);

        binderLogin.forField(password)
                .asRequired("Password is required")
                .bind(userObj -> "", (userObj, s) -> {});

        Button submitButton = new Button("Login", event -> {
            if (binderLogin.validate().isOk()) {
                try {
                    authService.authenticate(email.getValue(), password.getValue());
                    UI.getCurrent().navigate("dashboard");
                } catch (AuthService.AuthException e) {
                    error.setVisible(true);
                }
            }
        });

        Binder<User> binderReset = new Binder<>(User.class);

        binderReset.forField(email)
                .withValidator(mail -> mail != null && mail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"), "Invalid email address")
                .bind(User::getEmail, User::setEmail);

        Button forgotPasswordButton = new Button("Forgot password", event -> {
            if (binderReset.validate().isOk()) {
                resetService.createPasswordResetToken(email.getValue());
                Notification.show("If your email exists, a reset link has been sent.");
            }
        });

        FormLayout loginForm = new FormLayout();
        loginForm.addFormRow(email, password);
        loginForm.addFormRow(error);
        loginForm.setColspan(error, 2);
        loginForm.addFormRow(forgotPasswordButton, submitButton);

        loginForm.setAutoResponsive(true);

        box.add(loginForm);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
        if (authService.getUserRepositoryCount() == 0) {
            beforeEnterEvent.forwardTo(RegisterView.class);
        }
    }
}
