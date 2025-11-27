package de.ateam.veranstaltungsmanagement.views.auth;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import de.ateam.veranstaltungsmanagement.data.entity.PasswordResetToken;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;
import de.ateam.veranstaltungsmanagement.data.service.PasswordResetService;
import org.springframework.web.bind.annotation.RequestParam;

@Route(value = "auth/resetPassword")
@PageTitle("Reset Password")
public class ResetPasswordView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthService authService;

    ResetPasswordView(AuthService authService, PasswordResetService resetService, @RequestParam PasswordResetToken passwordResetToken) {
        setId("resetPasswordView");

        this.authService = authService;

        if (!resetService.validateToken(passwordResetToken.getUuid().toString())) {
            add(new Span("Invalid or expired token."));
            return;
        }

        PasswordField newPassword = new PasswordField("New Password");
        PasswordField confirmPassword = new PasswordField("Confirm Password");
        Button resetButton = new Button("Reset Password");

        resetButton.addClickListener(e -> {
            if (!newPassword.getValue().equals(confirmPassword.getValue())) {
                Notification.show("Passwords do not match");
                return;
            }
            resetService.updatePassword(passwordResetToken.getUuid().toString(), newPassword.getValue());
        });

        add(newPassword, confirmPassword, resetButton);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
        if (authService.getUserRepositoryCount() == 0) {
            beforeEnterEvent.forwardTo(RegisterView.class);
        }
    }
}
