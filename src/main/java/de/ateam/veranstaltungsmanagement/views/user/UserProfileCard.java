package de.ateam.veranstaltungsmanagement.views.user;

import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.StreamResource;
import de.ateam.veranstaltungsmanagement.data.entity.User;

import java.io.ByteArrayInputStream;

public class UserProfileCard extends HorizontalLayout {

    public Button logoutButton;
    public Avatar avatar;


    public UserProfileCard(User user, boolean logout) {

        // Profile image (left)
        avatar = new Avatar(user.getFirstName() + " " + user.getLastName());
        avatar.getElement().setAttribute("tabindex", "-1");
        avatar.setWidth("48px");
        avatar.setHeight("48px");

        // Username (top right)
        Span usernameSpan = new Span(user.getFirstName() + " " + user.getLastName());
        usernameSpan.getStyle()
                .set("font-weight", "600")
                .set("font-size", "14px")
                .set("width", "100%")
                .set("overflow", "hidden")
                .set("text-overflow", "ellipsis");

        // Email (bottom right)
        Span emailSpan = new Span(user.getEmail());
        emailSpan.getStyle()
                .set("font-size", "12px")
                .set("color", "#666")
                .set("width", "100%")
                .set("overflow", "hidden")
                .set("text-overflow", "ellipsis");

        // Right side layout
        VerticalLayout textLayout = new VerticalLayout(usernameSpan, emailSpan);
        textLayout.setPadding(false);
        textLayout.setSpacing(false);
        textLayout.setWidthFull();
        textLayout.getStyle().set("min-width", "0");

        // Logout button
        logoutButton = new Button(VaadinIcon.SIGN_OUT.create());
        logoutButton.addThemeVariants(ButtonVariant.LUMO_ERROR);

        // Main layout
        setAlignItems(Alignment.CENTER);
        setSpacing(true);
        add(avatar, textLayout);
        if (logout) add(logoutButton);

        // Gray highlight background
        getStyle()
                .set("background", "#f2f2f2")
                .set("border-radius", "8px")
                .set("padding", "8px 12px");


        if (user.getProfilePicture() != null && user.getProfilePicture().length > 0) {
            StreamResource resource = new StreamResource("avatar.png",
                    () -> new ByteArrayInputStream(user.getProfilePicture()));


            avatar.setImageResource(resource);
        }
    }
}
