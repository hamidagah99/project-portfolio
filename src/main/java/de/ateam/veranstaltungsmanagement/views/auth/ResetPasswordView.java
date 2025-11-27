package de.ateam.veranstaltungsmanagement.views.auth;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;

@Route(value = "auth/resetPassword")
@PageTitle("Reset Password")
public class ResetPasswordView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthService authService;

    ResetPasswordView(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
        if (authService.getUserRepositoryCount() == 0) {
            beforeEnterEvent.forwardTo(RegisterView.class);
        }
    }
}
