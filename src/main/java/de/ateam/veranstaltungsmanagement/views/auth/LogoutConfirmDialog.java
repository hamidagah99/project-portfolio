package de.ateam.veranstaltungsmanagement.views.auth;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.VaadinSession;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;
import de.ateam.veranstaltungsmanagement.views.base.UserProfileCard;

public class LogoutConfirmDialog extends Dialog {

    public Button confirmButton;
    public Button cancelButton;

    public LogoutConfirmDialog(AuthService authService) {
        setWidth("400px");
        setCloseOnEsc(false);
        setCloseOnOutsideClick(false);

        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setSpacing(false);

        H3 title = new H3("Möchtest du dich ausloggen?");
        title.getStyle().set("margin", "0");

        VerticalLayout header = new VerticalLayout(title);
        header.setPadding(true);
        header.setSpacing(false);

        VerticalLayout body = new VerticalLayout();
        body.add(new UserProfileCard(VaadinSession.getCurrent().getAttribute(User.class), false));
        body.add(new Span("Du bist noch mit diesem Account eingeloggt."));
        body.setAlignItems(FlexComponent.Alignment.CENTER);

        confirmButton = new Button("Ausloggen");
        confirmButton.addThemeVariants(ButtonVariant.LUMO_ERROR);

        cancelButton = new Button("Abbrechen");
        cancelButton.focus();

        HorizontalLayout footer = new HorizontalLayout(cancelButton, confirmButton);
        footer.setPadding(true);
        footer.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        footer.setWidthFull();

        layout.add(header, body, footer);

        add(layout);
    }
}
