package de.ateam.veranstaltungsmanagement.views.workshop;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import com.vaadin.flow.component.tabs.TabSheet;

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

        // Tabs
        TabSheet workshopTabs = new TabSheet();
        workshopTabs.setWidth("100%");

        // Dummy DATA
        // 1. Gebucht
        List<WorkshopItem> futureItems = new ArrayList<>();
        futureItems.add(new WorkshopItem("Projektmanagement I", "12.12.2025", "Soft Skills", "Online"));
        futureItems.add(new WorkshopItem("Einführung in Java", "15.01.2026", "IT-Kompetenz", "Präsenz"));

        // 2. Absolviert
        List<WorkshopItem> pastItems = new ArrayList<>();
        pastItems.add(new WorkshopItem("Rhetorik für Anfänger", "10.10.2024", "Soft Skills", "Präsenz"));
        pastItems.add(new WorkshopItem("Python Data Science", "05.09.2024", "IT-Kompetenz", "Online"));

        // 3. Archiviert
        List<WorkshopItem> archiveItems = new ArrayList<>();
        archiveItems.add(new WorkshopItem("Excel 2010 Basics", "14.03.2022", "IT-Kompetenz", "Präsenz"));
        archiveItems.add(new WorkshopItem("Zeitmanagement 2022", "22.01.2022", "Soft Skills", "Online"));

        // TAB 1, GEBUCHT
        Grid<WorkshopItem> futureGrid = new Grid<>(WorkshopItem.class, false);
        futureGrid.addColumn(WorkshopItem::getTitle).setHeader("Titel").setAutoWidth(true);
        futureGrid.addColumn(WorkshopItem::getDate).setHeader("Datum").setAutoWidth(true);
        futureGrid.addColumn(WorkshopItem::getCategory).setHeader("Kategorie").setAutoWidth(true);

        futureGrid.addComponentColumn(item -> {
            Button detailsBtn = new Button("Details");
            detailsBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
            detailsBtn.addClickListener(click -> {
                click.getSource().getUI().ifPresent(ui ->
                        ui.navigate(WorkshopDetailView.class, item.getTitle())
                );
            });
            return detailsBtn;
        }).setHeader("Aktion");
        futureGrid.setItems(futureItems);

        // TAB 2, ABSOLVIERT
        Grid<WorkshopItem> pastGrid = new Grid<>(WorkshopItem.class, false);
        pastGrid.addColumn(WorkshopItem::getTitle).setHeader("Titel").setAutoWidth(true);
        pastGrid.addColumn(WorkshopItem::getDate).setHeader("Datum").setAutoWidth(true);

        pastGrid.addComponentColumn(item -> {
            HorizontalLayout actions = new HorizontalLayout();

            Button certBtn = new Button(VaadinIcon.DOWNLOAD.create());
            certBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            certBtn.setTooltipText("Zertifikat");
            certBtn.addClickListener(click -> Notification.show("Download gestartet..."));

            Button rateBtn = new Button(VaadinIcon.STAR.create());
            rateBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_PRIMARY);
            rateBtn.setTooltipText("Bewerten");
            rateBtn.addClickListener(click -> Notification.show("Bewertung öffnen..."));

            actions.add(certBtn, rateBtn);
            return actions;
        }).setHeader("Funktionen");
        pastGrid.setItems(pastItems);



        // TAB 3, ARCHIVIERT
        Grid<WorkshopItem> archiveGrid = new Grid<>(WorkshopItem.class, false);
        archiveGrid.addColumn(WorkshopItem::getTitle).setHeader("Titel (Archiv)");
        archiveGrid.addColumn(WorkshopItem::getDate).setHeader("Datum");
        archiveGrid.addColumn(WorkshopItem::getCategory).setHeader("Kategorie");


        archiveGrid.setItems(archiveItems);


        // BUILD LAYOUT
        Div futureContainer = new Div(futureGrid);
        futureContainer.setSizeFull();

        Div pastContainer = new Div(pastGrid);
        pastContainer.setSizeFull();

        Div archiveContainer = new Div(archiveGrid);
        archiveContainer.setSizeFull();

        workshopTabs.add("Gebucht", futureContainer);
        workshopTabs.add("Absolviert", pastContainer);
        workshopTabs.add("Archiviert", archiveContainer);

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