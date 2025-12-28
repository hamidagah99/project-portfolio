package de.ateam.veranstaltungsmanagement.views.auth;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.*;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;
import de.ateam.veranstaltungsmanagement.data.service.PasswordResetService;
import de.ateam.veranstaltungsmanagement.views.base.BaseView;

@Menu(order = 11, icon = "vaadin:play-circle", title = "Login")
@Route(value = "auth/login")
@PageTitle("Login")
public class LoginView extends BaseView implements BeforeEnterObserver {
    private final AuthService authService;

    public LoginView(AuthService authService, PasswordResetService resetService) {
        setId("loginView");

        this.authService = authService;

        this.setSizeFull();
        this.setJustifyContentMode(JustifyContentMode.CENTER);
        this.setAlignItems(FlexComponent.Alignment.CENTER);

        Div box = new Div();
        box.setText(getTranslation("login.title"));
        box.getStyle().set("padding", "20px");
        box.getStyle().set("background", "#f0f0f0");
        box.getStyle().set("border-radius", "8px");

        this.add(box);

        TextField email = new TextField(getTranslation("login.field.email"));
        email.setRequired(true);

        PasswordField password = new PasswordField(getTranslation("login.field.password"));
        password.setRequired(true);

        Span error = new Span(getTranslation("login.error.auth"));
        error.getStyle().set("color", "var(--lumo-error-text-color)");
        error.setVisible(false);

        Binder<User> binderLogin = new Binder<>(User.class);

        binderLogin.forField(email)
                .withValidator(mail -> mail != null && mail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"), getTranslation("login.error.email"))
                .bind(User::getEmail, User::setEmail);

        binderLogin.forField(password)
                .asRequired(getTranslation("login.error.passwordRequired"))
                .bind(userObj -> "", (userObj, s) -> {});

        Button submitButton = new Button(getTranslation("login.button.submit"), event -> {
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
                .withValidator(mail -> mail != null && mail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"), getTranslation("login.error.email"))
                .bind(User::getEmail, User::setEmail);

        Button forgotPasswordButton = new Button(getTranslation("login.button.forgot"), event -> {
            if (binderReset.validate().isOk()) {
                resetService.createPasswordResetToken(email.getValue());
                Notification.show(getTranslation("login.notification.reset"));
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