package de.ateam.veranstaltungsmanagement.views.base;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.server.menu.MenuConfiguration;
import com.vaadin.flow.server.menu.MenuEntry;

import static com.vaadin.flow.theme.lumo.LumoUtility.*;

@Layout
public final class MainLayout extends AppLayout {

    MainLayout() {
        setPrimarySection(Section.DRAWER);
        addToDrawer(new Scroller(createSideNav()));
        addToNavbar(true, createHeader(), new Div());
    }

    private Div createHeader() {
        // Application Logo
        Image favicon = new Image("favicon.ico", "EventFlow Logo");
        favicon.setWidth("32px");
        favicon.setHeight("32px");

        // Uni Logo (Icon)
        var uniLogo = new Div();
        uniLogo.addClassNames("logo-placeholder");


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

        titleContainer.add(favicon, appName, appSubtitle);



        // 3. Final Header Layout
        var header = new Div(titleContainer, uniLogo);

        header.addClassNames(
                "unigruen-bg",
                "fixed-header-height",
                Display.FLEX,
                Width.FULL,
                JustifyContent.BETWEEN,

                // ADJUSTMENT: Use specific padding classes for better control:
                Padding.Start.LARGE,      // Large padding on the LEFT side (start)
                Padding.End.SMALL,        // Large padding on the RIGHT side (end)

                Gap.MEDIUM,
                AlignItems.CENTER,
                BorderRadius.MEDIUM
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


    public  Div createFooter() {
        var footerText = new Span("© 2025 Verwaltungsmanagement, Bergische Universität Wuppertal");
        footerText.addClassNames(FontSize.SMALL, "text-white"); // Use high contrast for text

        var footer = new Div(footerText);

        // Apply Unigrün background and standard padding
        footer.addClassNames(
                "unigruen-bg",
                Width.FULL,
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
