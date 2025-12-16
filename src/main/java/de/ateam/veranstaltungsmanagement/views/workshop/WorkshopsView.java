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
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import de.ateam.veranstaltungsmanagement.data.entity.TimeSlot;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.repository.WorkshopRepository;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@AnonymousAllowed
@Menu(order = 1, icon = "lumo:list", title = "Workshops")
@Route(value = "workshops", layout = MainLayout.class)
@PageTitle("Workshops")
public class WorkshopsView extends VerticalLayout {

    public WorkshopsView(WorkshopRepository workshopRepository) {
        this.setSizeFull();
        this.setPadding(true);
        this.setSpacing(true);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        this.add(new H2("Workshop-Übersicht"));

        // Tabs
        TabSheet workshopTabs = new TabSheet();
        workshopTabs.setWidth("100%");


        ZonedDateTime now = ZonedDateTime.now();

        // 1. Fetch ALL data from the database
        List<Workshop> allWorkshops = workshopRepository.findAllWithTimeSlots();

        // 2. Filter data for the three tabs based on date

        // TAB 1, GEBUCHT: Workshops that start in the future
        List<Workshop> futureItems = allWorkshops.stream()
                .filter(w -> Arrays.stream(w.getTimeSlots().toArray()).findAny().isPresent() && ((TimeSlot) w.getTimeSlots().toArray()[0]).getStart() != null && ((TimeSlot) w.getTimeSlots().toArray()[0]).getStart().isAfter(now))
                .collect(Collectors.toList());

        // TAB 2, ABSOLVIERT: Workshops that have ended in the past
        // (but not more than one year ago)
        List<Workshop> pastItems = allWorkshops.stream()
                .filter(w -> Arrays.stream(w.getTimeSlots().toArray()).findAny().isPresent() && ((TimeSlot) w.getTimeSlots().toArray()[0]).getEnd() != null && ((TimeSlot) w.getTimeSlots().toArray()[0]).getEnd().isBefore(now) && ((TimeSlot) w.getTimeSlots().toArray()[0]).getEnd().isAfter(now.minusYears(1)))
                .collect(Collectors.toList());

        // TAB 3, ARCHIVIERT: Very old workshops (ended more than one year ago)
        List<Workshop> archiveItems = allWorkshops.stream()
                .filter(w -> Arrays.stream(w.getTimeSlots().toArray()).findAny().isPresent() && ((TimeSlot) w.getTimeSlots().toArray()[0]).getEnd() != null && ((TimeSlot) w.getTimeSlots().toArray()[0]).getEnd().isBefore(now.minusYears(1)))
                .collect(Collectors.toList());

        // TAB 4, VERFÜGBAR:
        List<Workshop> availableItems = allWorkshops.stream().toList();


        // TAB 1, GEBUCHT
        Grid<Workshop> futureGrid = new Grid<>(Workshop.class, false);
        futureGrid.addColumn(Workshop::getTitle).setHeader("Titel").setAutoWidth(true);
        futureGrid.addColumn(workshop -> ((TimeSlot) workshop.getTimeSlots().toArray()[0]).getEnd().format(formatter)).setHeader("Datum").setAutoWidth(true);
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
        pastGrid.addColumn(workshop -> ((TimeSlot) workshop.getTimeSlots().toArray()[0]).getEnd().format(formatter)).setHeader("Datum").setAutoWidth(true);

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
        archiveGrid.addColumn(Workshop::getTitle).setHeader("Titel");
        archiveGrid.addColumn(workshop -> ((TimeSlot) workshop.getTimeSlots().toArray()[0]).getEnd().format(formatter)).setHeader("Datum");
        archiveGrid.addColumn(Workshop::getCategory).setHeader("Kategorie");

        archiveGrid.setItems(archiveItems);


        // TAB 4, VERFÜGBAR
        Grid<Workshop> availableGrid = new Grid<>(Workshop.class, false);
        availableGrid.addColumn(Workshop::getTitle).setHeader("Titel");
        availableGrid.addColumn(Workshop::getCategory).setHeader("Kategorie");

        availableGrid.addComponentColumn(item -> {
            Button detailsBtn = new Button("Details");
            detailsBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
            detailsBtn.addClickListener(click -> click.getSource().getUI().ifPresent(ui ->
                    ui.navigate(WorkshopsDetailView.class, item.getUuid().toString())
            ));
            return detailsBtn;
        }).setHeader("Aktion");

        availableGrid.setItems(availableItems);


        // BUILD LAYOUT
        Div futureContainer = new Div(futureGrid);
        futureContainer.setSizeFull();

        Div pastContainer = new Div(pastGrid);
        pastContainer.setSizeFull();

        Div archiveContainer = new Div(archiveGrid);
        archiveContainer.setSizeFull();

        Div availableContainer = new Div(availableGrid);
        availableContainer.setSizeFull();

        workshopTabs.add("Gebucht", futureContainer);
        workshopTabs.add("Absolviert", pastContainer);
        workshopTabs.add("Archiviert", archiveContainer);
        workshopTabs.add("Alle", availableContainer);

        this.add(workshopTabs);
    }
}