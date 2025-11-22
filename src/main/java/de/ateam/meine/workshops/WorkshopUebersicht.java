package de.ateam.meine.workshops;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;

import java.util.ArrayList;
import java.util.List;

@Route("meine-workshops")
@PageTitle("Meine Workshops | BU Wuppertal")
@SpringComponent
@UIScope
public class WorkshopUebersicht extends VerticalLayout {

    public WorkshopUebersicht() {
        this.setSizeFull();
        this.setPadding(true);
        this.setSpacing(true);

        this.add(new H2("Workshop-Übersicht"));

        //  Tabs
        TabSheet workshopTabs = new TabSheet();
        workshopTabs.setWidth("100%");

        //  Data
        List<WorkshopItem> items = new ArrayList<>();
        items.add(new WorkshopItem("Projektmanagement I", "12.12.2025", "Soft Skills", "Online"));
        items.add(new WorkshopItem("Einführung in Java", "15.01.2026", "IT-Kompetenz", "Präsenz"));
        items.add(new WorkshopItem("Wissenschaftliches Schreiben", "20.02.2026", "Methodik", "Hybrid"));

        //  Grid
        Grid<WorkshopItem> grid = new Grid<>(WorkshopItem.class, false);

        grid.addColumn(WorkshopItem::getTitle).setHeader("Titel").setAutoWidth(true);
        grid.addColumn(WorkshopItem::getDate).setHeader("Datum").setAutoWidth(true);
        grid.addColumn(WorkshopItem::getCategory).setHeader("Kategorie").setAutoWidth(true);

        //  Details Button
        grid.addComponentColumn(item -> {
            Button detailsBtn = new Button("Details");
            detailsBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);

            detailsBtn.addClickListener(click -> {
                // Navigate to the Detail View and pass the Title
                click.getSource().getUI().ifPresent(ui ->
                        ui.navigate(WorkshopDetailView.class, item.getTitle())
                );
            });

            return detailsBtn;
        }).setHeader("Aktion");

        grid.setItems(items);

        // Add Grid to Tab
        Div container = new Div(grid);
        container.setSizeFull();

        workshopTabs.add("Gebucht", container);
        workshopTabs.add("Absolviert", new VerticalLayout(new H2("Keine Daten")));
        workshopTabs.add("Archiviert", new VerticalLayout(new H2("Keine Daten")));

        this.add(workshopTabs);
    }

    // Helper Class
    public static class WorkshopItem {
        private String title;
        private String date;
        private String category;
        private String format;

        public WorkshopItem(String title, String date, String category, String format) {
            this.title = title;
            this.date = date;
            this.category = category;
            this.format = format;
        }

        public String getTitle() { return title; }
        public String getDate() { return date; }
        public String getCategory() { return category; }
        public String getFormat() { return format; }
    }
}