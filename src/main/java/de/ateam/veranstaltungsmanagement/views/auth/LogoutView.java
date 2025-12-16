package de.ateam.veranstaltungsmanagement.views.auth;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;

@Menu(order = 12, icon = "vaadin:close", title = "Logout")
@Route("auth/logout")
@PageTitle("Logout")
public class LogoutView extends Composite<VerticalLayout> {
    LogoutView() {
        VaadinSession.getCurrent().getSession().invalidate();
        VaadinSession.getCurrent().close();
        UI.getCurrent().navigate("");
    }
}
