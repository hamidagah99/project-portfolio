package de.ateam.veranstaltungsmanagement.views.base;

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
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.menu.MenuConfiguration;
import com.vaadin.flow.server.menu.MenuEntry;

import java.util.Locale;

import static com.vaadin.flow.theme.lumo.LumoUtility.*;

@Layout
public final class MainLayout extends AppLayout {

    MainLayout() {
        addToDrawer(new Scroller(createSideNav()));
        addToNavbar(true, createHeader());
        addToDrawer(createFooter());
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


        // Uni Logo (Icon)
        var uniLogo = new Div();
        uniLogo.addClassNames("logo-placeholder");

        // 3. Final Header Layout
        var header = new Header(titleContainer, langBtn, uniLogo);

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
        nav.addClassNames(Margin.Horizontal.MEDIUM);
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
        var footerText = new Paragraph("© 2025 A-Team");
        footerText.addClassNames(FontSize.SMALL, "text-white"); // Use high contrast for text

        var footer = new Footer(footerText);

        // Apply Unigrün background and standard padding
        footer.addClassNames(
                "unigruen-bg",
                Display.FLEX,
                JustifyContent.CENTER,
                AlignItems.CENTER,
                Padding.Vertical.MEDIUM,
                Padding.Horizontal.LARGE
        );

        // Set a slight margin on top to separate it visually from content if needed
        footer.addClassNames(Margin.Top.XLARGE);

        return footer;
    }
}