package de.ateam.veranstaltungsmanagement.views.auth;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

@Route("auth/logout")
@PageTitle("Logout")
public class LogoutView extends Composite<VerticalLayout> {
    LogoutView() {
        UI.getCurrent().getPage().setLocation("home");
        VaadinSession.getCurrent().getSession().invalidate();
        VaadinSession.getCurrent().close();
    }
}
