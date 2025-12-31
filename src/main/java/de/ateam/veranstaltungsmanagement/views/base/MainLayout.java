package de.ateam.veranstaltungsmanagement.views.base;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.menu.MenuConfiguration;
import com.vaadin.flow.server.menu.MenuEntry;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;
import de.ateam.veranstaltungsmanagement.views.auth.LoginView;
import de.ateam.veranstaltungsmanagement.views.auth.LogoutConfirmDialog;
import de.ateam.veranstaltungsmanagement.views.auth.RegisterView;

import java.time.LocalDate;

import static com.vaadin.flow.theme.lumo.LumoUtility.*;

@Layout
public final class MainLayout extends AppLayout {

    private final AuthService authService;

    private final VerticalLayout footerLayout = new VerticalLayout();

    MainLayout(AuthService authService) {
        this.authService = authService;
        addToDrawer(new Scroller(createSideNav()));
        addToNavbar(false, createHeader());
        footerLayout.add(createFooter());
        footerLayout.setPadding(false);
        footerLayout.setAlignItems(FlexComponent.Alignment.STRETCH);
        addToDrawer(footerLayout);
    }

    private Header createHeader() {
        // Application Logo
        Image favicon = new Image("favicon.ico", "EventFlow Logo");
        favicon.setWidth("50px");
        favicon.setHeight("50px");
        favicon.addClassNames(Padding.MEDIUM);

        // 2. Title and Subtitle container
        var titleContainer = new Div();

        // Application Name (Title)
        var appName = new Span("EventFlow");
        // Apply bold font weight and large size
        appName.addClassNames(FontWeight.BOLD, FontSize.XLARGE, Display.BLOCK, "text-white");

        // Application Subtitle/Motto
        var appSubtitle = new Span("Digitale Lösungen für die Verwaltung");
        // Apply smaller, secondary text color
        appSubtitle.addClassNames("text-white", FontSize.SMALL);

        titleContainer.add(favicon, new Div(appName, appSubtitle));
        titleContainer.addClassNames(
                Display.FLEX,
                JustifyContent.BETWEEN,
                AlignItems.CENTER);

        // Uni Logo (Icon)
        var uniLogo = new Div();
        uniLogo.addClassNames("logo-placeholder");

        // 3. Final Header Layout
        var header = new Header(titleContainer, uniLogo);

        header.addClassNames(
                "unigruen-bg",
                "fixed-header-height",
                Display.FLEX,
                Width.FULL,
                JustifyContent.BETWEEN,
                Gap.MEDIUM,
                AlignItems.CENTER
        );
        return header;
    }

    private SideNav createSideNav() {
        var nav = new SideNav();
        nav.addClassNames(Margin.MEDIUM);
        MenuConfiguration.getMenuEntries().forEach(entry -> nav.addItem(createSideNavItem(entry)));
        return nav;
    }

    private SideNavItem createSideNavItem(MenuEntry menuEntry) {
        if (menuEntry.icon() != null) {
            return new SideNavItem(menuEntry.title(), menuEntry.path(), new Icon(menuEntry.icon()));
        } else {
            return new SideNavItem(menuEntry.title(), menuEntry.path());
        }
    }

    public Footer createFooter() {
        VerticalLayout layout = new VerticalLayout();
        layout.setPadding(false);
        layout.setClassName(AlignItems.STRETCH);
        layout.getStyle().set("gap", "0");

        if (VaadinSession.getCurrent().getAttribute(User.class) != null) {
            UserProfileCard user = new UserProfileCard(VaadinSession.getCurrent().getAttribute(User.class), true);
            user.logoutButton.addClickListener(event -> {
                LogoutConfirmDialog logoutConfirmDialog = new LogoutConfirmDialog(authService);
                logoutConfirmDialog.confirmButton.addClickListener(e -> {logoutConfirmDialog.close(); authService.logout(); UI.getCurrent().navigate("");});
                logoutConfirmDialog.cancelButton.addClickListener(e -> logoutConfirmDialog.close());
                logoutConfirmDialog.open();
            });

            user.addClassNames(Margin.MEDIUM);

            layout.add(user);
        } else {
            HorizontalLayout horizontal = new HorizontalLayout();
            Button loginButton = new Button("Anmelden", e -> UI.getCurrent().navigate(LoginView.class));
            loginButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            horizontal.add(loginButton, new Button("Registrieren", e -> UI.getCurrent().navigate(RegisterView.class)));
            horizontal.setAlignItems(FlexComponent.Alignment.CENTER);
            horizontal.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
            horizontal.addClassNames(Margin.MEDIUM);
            layout.add(horizontal);
        }

        Paragraph footerText = new Paragraph("© " + LocalDate.now().getYear() + " A-Team");
        footerText.addClassNames(FontSize.SMALL, "text-white"); // Use high contrast for text

        // Apply Unigrün background and standard padding
        footerText.addClassNames(
                "unigruen-bg",
                Display.FLEX,
                JustifyContent.CENTER,
                AlignItems.CENTER,
                Padding.Vertical.MEDIUM,
                Padding.Horizontal.LARGE,
                Margin.NONE
        );

        layout.add(footerText);

        Footer footer = new Footer(layout);

        footer.addClassNames(
                Display.FLEX,
                JustifyContent.CENTER,
                AlignItems.CENTER,
                Margin.NONE,
                Padding.NONE
        );

        // Set a slight margin on top to separate it visually from content if needed
        footer.addClassNames(Margin.Top.XLARGE);

        return footer;
    }

    public void updateFooter() {
        footerLayout.removeAll();
        footerLayout.add(createFooter());
    }
}
