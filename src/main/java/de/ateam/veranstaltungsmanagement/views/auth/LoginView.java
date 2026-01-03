package de.ateam.veranstaltungsmanagement.views.auth;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;
import de.ateam.veranstaltungsmanagement.data.service.PasswordResetService;
import de.ateam.veranstaltungsmanagement.views.landing.DashboardView;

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
        box.add(new H3("Login"));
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
        submitButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submitButton.getElement().setAttribute("autofocus", "true");
        submitButton.addClickShortcut(Key.ENTER);

        Button switchToRegister = new Button("Register instead?", e -> UI.getCurrent().navigate(RegisterView.class));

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

        HorizontalLayout footer = new HorizontalLayout(forgotPasswordButton, switchToRegister, submitButton);
        footer.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        footer.setWidthFull();
        footer.getStyle().set("padding-top", "10px");

        loginForm.setColspan(footer, 2);
        loginForm.add(footer);

        loginForm.setAutoResponsive(true);

        box.add(loginForm);

        if (VaadinSession.getCurrent().getAttribute(User.class) != null) {
            LogoutConfirmDialog logoutConfirmDialog = new LogoutConfirmDialog(authService);
            logoutConfirmDialog.confirmButton.addClickListener(e -> {logoutConfirmDialog.close(); authService.logout();});
            logoutConfirmDialog.cancelButton.addClickListener(e -> {logoutConfirmDialog.close(); UI.getCurrent().navigate(DashboardView.class);});
            logoutConfirmDialog.open();
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
        if (authService.getUserRepositoryCount() == 0) {
            beforeEnterEvent.forwardTo(RegisterView.class);
        }
    }
}
