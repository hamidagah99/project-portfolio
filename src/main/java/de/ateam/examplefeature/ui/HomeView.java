package de.ateam.base.ui;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import static com.vaadin.flow.theme.lumo.LumoUtility.Margin; // Import necessary for spacing

/**
 * The main view shown at the application's root URL.
 */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Home | Verwaltungsmanagement")
public class HomeView extends VerticalLayout {

    public HomeView() {
        // 1. Layout Setup
        // REMOVE setSizeFull() to allow content overflow and scrolling.
        setWidthFull();
        setSpacing(false); // Remove default vertical spacing between components
        setPadding(true);
        // The AppLayout handles the global scroll, but this ensures the content expands.


        // 2. Main Content
        // We use a VerticalLayout wrapper for the core content to manage its alignment/spacing.
        var mainContent = new VerticalLayout();
        mainContent.setWidthFull();
        mainContent.setAlignItems(Alignment.CENTER);
        mainContent.setSpacing(true);
        mainContent.setPadding(true);

        // Your existing title
        var title = new H1("🏛️ Willkommen im Verwaltungsmanagement!");

        mainContent.add(title);
        mainContent.add(new Paragraph("Dies ist die Startseite Ihrer Anwendung. Die globale Fußzeile befindet sich am Ende des scrollbaren Inhalts."));

        // 3. Spacer Content (FORCES SCROLLING)
        // This block adds dummy content to ensure the page height exceeds the viewport,
        // pushing the footer down and making the main content area scrollable.
        var spacer = new VerticalLayout();
        spacer.setWidthFull();
        spacer.setSpacing(false);
        for (int i = 1; i <= 30; i++) {
            var p = new Paragraph("Scrollbarer Inhalt Block " + i + ".");
            p.addClassNames(Margin.Bottom.MEDIUM);
            spacer.add(p);
        }

        // 4. Footer Instance (Must be the last component added)
        // We call the public createFooter() method from MainLayout to get the footer component.
        var footer = new MainLayout().createFooter();

        // Add all components in order
        add(mainContent, spacer, footer);
    }
}