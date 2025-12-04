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
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.repository.WorkshopRepository;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

@Route("workshops")
@PageTitle("Workshops")
@SpringComponent
@UIScope
public class WorkshopsView extends VerticalLayout {

    public WorkshopsView(WorkshopRepository workshopRepository) {
        this.setSizeFull();
        this.setPadding(true);
        this.setSpacing(true);

        this.add(new H2("Workshop-Übersicht"));

        // Tabs
        TabSheet workshopTabs = new TabSheet();
        workshopTabs.setWidth("100%");

        // Dummy DATA
        // 1. Gebucht
        List<Workshop> futureItems = new ArrayList<>();
        futureItems.add(new Workshop("Projektmanagement I", ZonedDateTime.now(), "Soft Skills", "Online"));
        futureItems.add(new Workshop("Einführung in Java", ZonedDateTime.now(), "IT-Kompetenz", "Präsenz"));

        // 2. Absolviert
        List<Workshop> pastItems = new ArrayList<>();
        pastItems.add(new Workshop("Rhetorik für Anfänger", ZonedDateTime.now(), "Soft Skills", "Präsenz"));
        pastItems.add(new Workshop("Python Data Science", ZonedDateTime.now(), "IT-Kompetenz", "Online"));

        // 3. Archiviert
        List<Workshop> archiveItems = new ArrayList<>();
        archiveItems.add(new Workshop("Excel 2010 Basics", ZonedDateTime.now(), "IT-Kompetenz", "Präsenz"));
        archiveItems.add(new Workshop("Zeitmanagement 2022", ZonedDateTime.now(), "Soft Skills", "Online"));

        // TAB 1, GEBUCHT
        Grid<Workshop> futureGrid = new Grid<>(Workshop.class, false);
        futureGrid.addColumn(Workshop::getTitle).setHeader("Titel").setAutoWidth(true);
        futureGrid.addColumn(Workshop::getDate).setHeader("Datum").setAutoWidth(true);
        futureGrid.addColumn(Workshop::getCategory).setHeader("Kategorie").setAutoWidth(true);

        futureGrid.addComponentColumn(item -> {
            Button detailsBtn = new Button("Details");
            detailsBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
            detailsBtn.addClickListener(click -> click.getSource().getUI().ifPresent(ui ->
                    ui.navigate(WorkshopsDetailView.class, item.getUuid().toString())
            ));
            return detailsBtn;
        }).setHeader("Aktion");
        futureGrid.setItems(futureItems);

        // TAB 2, ABSOLVIERT
        Grid<Workshop> pastGrid = new Grid<>(Workshop.class, false);
        pastGrid.addColumn(Workshop::getTitle).setHeader("Titel").setAutoWidth(true);
        pastGrid.addColumn(Workshop::getDate).setHeader("Datum").setAutoWidth(true);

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
        Grid<Workshop> archiveGrid = new Grid<>(Workshop.class, false);
        archiveGrid.addColumn(Workshop::getTitle).setHeader("Titel (Archiv)");
        archiveGrid.addColumn(Workshop::getDate).setHeader("Datum");
        archiveGrid.addColumn(Workshop::getCategory).setHeader("Kategorie");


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
}