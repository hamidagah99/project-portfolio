package de.ateam.veranstaltungsmanagement.views.base;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.server.VaadinSession;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;
import de.ateam.veranstaltungsmanagement.views.auth.LoginView;
import de.ateam.veranstaltungsmanagement.views.auth.LogoutConfirmDialog;
import de.ateam.veranstaltungsmanagement.views.auth.RegisterView;
import de.ateam.veranstaltungsmanagement.views.user.ProfileView;
import de.ateam.veranstaltungsmanagement.views.user.UserProfileCard;

import java.time.LocalDate;
import java.util.Locale;

import static com.vaadin.flow.theme.lumo.LumoUtility.*;

@Layout
public final class MainLayout extends AppLayout implements Translatable {

    private final AuthService authService;

    private final Scroller scroller = new Scroller();

    private final VerticalLayout footerLayout = new VerticalLayout();

    MainLayout(AuthService authService) {
        this.authService = authService;

        scroller.setContent(createSideNav());
        addToDrawer(scroller);
        addToNavbar(false, createHeader());
        footerLayout.add(createFooter());
        footerLayout.setPadding(false);
        footerLayout.setAlignItems(FlexComponent.Alignment.STRETCH);
        addToDrawer(footerLayout);
    }

    private Header createHeader() {
        Image favicon = new Image("favicon.ico", "EventFlow Logo");
        favicon.setWidth("50px");
        favicon.setHeight("50px");
        favicon.addClassNames(Padding.MEDIUM);

        var titleContainer = new Div();
        var appName = new Span("EventFlow");
        appName.addClassNames(FontWeight.BOLD, FontSize.XLARGE, Display.BLOCK, "text-white");

        var appSubtitle = new Span(getTranslation("app.subtitle"));
        appSubtitle.addClassNames("text-white", FontSize.SMALL);

        titleContainer.add(favicon, new Div(appName, appSubtitle));
        titleContainer.addClassNames(Display.FLEX, JustifyContent.BETWEEN, AlignItems.CENTER);

        var uniLogo = new Div();
        uniLogo.addClassNames("logo-placeholder");

        var header = new Header(titleContainer, uniLogo);
        header.addClassNames("unigruen-bg", "fixed-header-height", Display.FLEX, Width.FULL, JustifyContent.BETWEEN, Gap.MEDIUM, AlignItems.CENTER);
        return header;
    }

    private SideNav createSideNav() {
        var nav = new SideNav();
        nav.addClassNames(Margin.MEDIUM);
        User user = VaadinSession.getCurrent().getAttribute(User.class);
        if(user != null) {
            authService.getAuthorizedRoutes(user).forEach(r -> {
                if (r.visible())
                    nav.addItem(new SideNavItem(r.name(), r.path(), new Icon(r.icon())));
            });

            nav.addItem(new SideNavItem("Benutzerverwaltung",
                    de.ateam.veranstaltungsmanagement.views.user.UserManagementView.class,
                    com.vaadin.flow.component.icon.VaadinIcon.USERS.create()));
        }

        return nav;
    }
    public void updateNavbar() {
        scroller.setContent(createSideNav());
    }

    private Footer createFooter() {
        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setClassName(AlignItems.STRETCH);
        layout.getStyle().set("gap", "0");

        Button langBtn = new Button(getTranslation("language.button"));
        langBtn.addClassNames(Margin.MEDIUM);

        langBtn.addClickListener(e -> {
            Locale current = (Locale) VaadinSession.getCurrent().getAttribute("myLocale");
            if (current == null || current.equals(Locale.GERMAN)) {
                VaadinSession.getCurrent().setAttribute("myLocale", Locale.ENGLISH);
            } else {
                VaadinSession.getCurrent().setAttribute("myLocale", Locale.GERMAN);
            }
            e.getSource().getUI().ifPresent(ui -> ui.getPage().reload());
        });

        layout.add(langBtn);

        if (VaadinSession.getCurrent().getAttribute(User.class) != null) {
            // Capturing the user object to use for navigation
            User loggedInUser = VaadinSession.getCurrent().getAttribute(User.class);
            UserProfileCard userCard = new UserProfileCard(loggedInUser, true);

            // ADD THIS: Navigate to ProfileView when clicking the card
            userCard.addClickListener(e -> UI.getCurrent().navigate(ProfileView.class));
            userCard.getStyle().set("cursor", "pointer");

            userCard.avatar.getStyle().set("cursor", "pointer");

            userCard.logoutButton.addClickListener(event -> {
                LogoutConfirmDialog logoutConfirmDialog = new LogoutConfirmDialog(authService);
                logoutConfirmDialog.confirmButton.addClickListener(e -> {
                    logoutConfirmDialog.close();
                    authService.logout();
                    UI.getCurrent().navigate("");
                });
                logoutConfirmDialog.cancelButton.addClickListener(e -> logoutConfirmDialog.close());
                logoutConfirmDialog.open();
            });

            userCard.addClassNames(Margin.MEDIUM);
            layout.add(userCard);
        } else {
            HorizontalLayout horizontal = new HorizontalLayout();
            Button loginButton = new Button(getTranslation("login.button"), e -> UI.getCurrent().navigate(LoginView.class));
            loginButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            horizontal.add(loginButton, new Button(getTranslation("register.button"), e -> UI.getCurrent().navigate(RegisterView.class)));
            horizontal.setAlignItems(FlexComponent.Alignment.CENTER);
            horizontal.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
            horizontal.addClassNames(Margin.MEDIUM);
            layout.add(horizontal);
        }

        Paragraph footerText = new Paragraph("© " + LocalDate.now().getYear() + " A-Team");
        footerText.addClassNames(FontSize.SMALL, "text-white", "unigruen-bg", Display.FLEX, JustifyContent.CENTER, AlignItems.CENTER, Padding.Vertical.MEDIUM, Padding.Horizontal.LARGE, Margin.NONE);
        layout.add(footerText);

        Footer footer = new Footer(layout);
        footer.addClassNames(Display.FLEX, JustifyContent.CENTER, AlignItems.CENTER, Margin.NONE, Padding.NONE, Margin.Top.XLARGE);
        return footer;
    }

    public void updateFooter() {
        footerLayout.removeAll();
        footerLayout.add(createFooter());
    }


}