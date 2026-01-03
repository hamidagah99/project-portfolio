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
import de.ateam.veranstaltungsmanagement.views.auth.RegisterView;

import java.time.LocalDate;
import java.util.Locale;

import static com.vaadin.flow.theme.lumo.LumoUtility.*;

@Layout
public final class MainLayout extends AppLayout implements Translatable {

    private final AuthService authService;
    private Scroller scroller;
    private final Div footerLayout = new Div();

    public MainLayout(AuthService authService) {
        this.authService = authService;

        this.scroller = new Scroller(createSideNav());

        addToDrawer(scroller);
        addToNavbar(true, createHeader());

        updateFooter();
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

        Button langBtn = new Button("EN / DE");
        langBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_CONTRAST);
        langBtn.addClassNames("text-white", Margin.Right.MEDIUM);

        langBtn.addClickListener(e -> {
            Locale current = (Locale) VaadinSession.getCurrent().getAttribute("myLocale");
            if (current == null || current.equals(Locale.GERMAN)) {
                VaadinSession.getCurrent().setAttribute("myLocale", Locale.ENGLISH);
            } else {
                VaadinSession.getCurrent().setAttribute("myLocale", Locale.GERMAN);
            }
            e.getSource().getUI().ifPresent(ui -> ui.getPage().reload());
        });

        var uniLogo = new Div();
        uniLogo.addClassNames("logo-placeholder");

        var header = new Header(titleContainer, langBtn, uniLogo);
        header.addClassNames("unigruen-bg", "fixed-header-height", Display.FLEX, Width.FULL, JustifyContent.BETWEEN, Gap.MEDIUM, AlignItems.CENTER);
        return header;
    }

    private SideNav createSideNav() {
        SideNav nav = new SideNav();
        nav.addClassNames(Margin.MEDIUM);

        com.vaadin.flow.server.menu.MenuConfiguration.getMenuEntries().forEach(entry -> {
            if (entry.icon() != null) {
                nav.addItem(new SideNavItem(entry.title(), entry.path(), new Icon(entry.icon())));
            } else {
                nav.addItem(new SideNavItem(entry.title(), entry.path()));
            }
        });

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

        if (VaadinSession.getCurrent().getAttribute(User.class) != null) {
            // These files are currently missing from the merge, so I commented them to fix the errors
            // UserProfileCard user = new UserProfileCard(VaadinSession.getCurrent().getAttribute(User.class), true);
            // user.logoutButton.addClickListener(event -> { ... });
            // layout.add(user);

            // Temporary logout button until UserProfileCard is merged
            Button logoutBtn = new Button("Logout", e -> { authService.logout(); UI.getCurrent().navigate(""); });
            layout.add(logoutBtn);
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