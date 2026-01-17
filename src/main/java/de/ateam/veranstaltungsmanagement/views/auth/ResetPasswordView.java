package de.ateam.veranstaltungsmanagement.views.auth;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.*;
import de.ateam.veranstaltungsmanagement.data.entity.PasswordResetToken;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.repository.PasswordResetTokenRepository;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;
import de.ateam.veranstaltungsmanagement.data.service.PasswordResetService;
import de.ateam.veranstaltungsmanagement.views.base.BaseView;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Route(value = "auth/resetPassword")
@PageTitle("Reset Password")
public class ResetPasswordView extends BaseView implements BeforeEnterObserver {
    private final PasswordResetTokenRepository  tokenRepository;

    private final AuthService authService;

    private final PasswordResetService resetService;

    ResetPasswordView(PasswordResetTokenRepository passwordResetTokenRepository, AuthService authService, PasswordResetService resetService) {
        setId("resetPasswordView");

        this.tokenRepository = passwordResetTokenRepository;
        this.authService = authService;
        this.resetService = resetService;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
        if (authService.getUserRepositoryCount() == 0) {
            beforeEnterEvent.forwardTo(RegisterView.class);
        }

        QueryParameters queryParameters = beforeEnterEvent.getLocation().getQueryParameters();
        Map<String, List<String>> parametersMap = queryParameters.getParameters();

        String token;
        try {
            token = parametersMap.get("token").getFirst();
        } catch (NullPointerException e) {
            token = "";
        }

        this.setSizeFull();
        this.setJustifyContentMode(JustifyContentMode.CENTER);
        this.setAlignItems(FlexComponent.Alignment.CENTER);

        Div box = new Div();
        box.getStyle().set("padding", "20px");
        box.getStyle().set("background", "#f0f0f0");
        box.getStyle().set("border-radius", "8px");
        box.getStyle().set("max-width", "calc(100% - 40px)");

        H2 header = new H2(getTranslation("resetPassword.title"));
        box.add(header);

        this.add(box);

        try {
            if (!this.resetService.validateToken(token)) {
                box.add(new Paragraph(getTranslation("resetPassword.error.token")));
                return;
            }
        } catch (IllegalArgumentException | NullPointerException e) {
            box.add(new Paragraph(getTranslation("resetPassword.error.token")));
            return;
        }

        PasswordField password = new PasswordField(getTranslation("resetPassword.field.password"));
        password.setRequiredIndicatorVisible(true);

        PasswordField confirmPassword = new PasswordField(getTranslation("resetPassword.field.confirmPassword"));
        confirmPassword.setRequiredIndicatorVisible(true);

        Binder<User> binder = new Binder<>(User.class);
        PasswordResetToken resetToken = tokenRepository.getPasswordResetTokenByUuid(UUID.fromString(token));
        User user = resetToken.getUser();

        binder.forField(password)
                .withValidator(pw -> pw.length() >= 12, getTranslation("resetPassword.error.passwordLength"))
                .asRequired(getTranslation("resetPassword.error.passwordRequired"))
                .bind(User::getArgon2hash, User::setArgon2hash);

        binder.forField(confirmPassword)
                .withValidator(confPw -> confPw.length() >= 12, getTranslation("resetPassword.error.passwordLength"))
                .withValidator(confPw -> confPw.equals(password.getValue()), getTranslation("resetPassword.error.passwordMismatch"))
                .asRequired(getTranslation("resetPassword.error.confirmPasswordRequired"))
                .bind(userObj -> "", (userObj, s) -> {});

        Button submitButton = new Button(getTranslation("resetPassword.button.submit"), event -> {
            if (binder.validate().isOk()) {
                authService.updatePassword(user, password.getValue());
                tokenRepository.delete(resetToken);
                try {
                    authService.authenticate(user.getEmail(), password.getValue());
                    UI.getCurrent().navigate("dashboard");
                } catch (AuthService.AuthException ignored) {}
            }
        });
        submitButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submitButton.getElement().setAttribute("autofocus", "true");
        submitButton.addClickShortcut(Key.ENTER);
        submitButton.setWidthFull();

        FormLayout loginForm = new FormLayout();
        loginForm.addFormRow(password, confirmPassword);
        loginForm.addFormRow(submitButton);

        loginForm.setAutoResponsive(true);

        box.add(loginForm);
    }
}