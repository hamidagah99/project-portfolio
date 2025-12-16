package de.ateam.veranstaltungsmanagement.views.workshop;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import de.ateam.veranstaltungsmanagement.data.entity.TimeSlot;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.repository.WorkshopRepository;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;
import jakarta.annotation.security.PermitAll;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Month;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Route(value = "calendar", layout = MainLayout.class)
@PageTitle("Workshop Kalender")
@SpringComponent
@UIScope
@PermitAll
@Menu(order = 2, icon = "lumo:calendar", title = "Kalender")
public class WorkshopCalenderView extends VerticalLayout {

    private final WorkshopRepository workshopRepository;

    private Grid<Workshop> grid;
    private TextField searchField;
    private ComboBox<String> formatFilter;

    private ComboBox<Month> monthFilter;
    private ComboBox<Integer> yearFilter;
    private Button resetButton;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter ICS_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");

    public WorkshopCalenderView(WorkshopRepository workshopRepository) {
        this.workshopRepository = workshopRepository;

        this.setSizeFull();
        this.setPadding(true);
        this.setSpacing(true);

        this.add(new H2("Workshop Kalender"));

        // filter bar
        HorizontalLayout filterBar = new HorizontalLayout();
        filterBar.setWidthFull();
        filterBar.setAlignItems(Alignment.BASELINE);

        searchField = new TextField("Suche");
        searchField.setPlaceholder("...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> updateList());

        formatFilter = new ComboBox<>("Format");
        formatFilter.setItems("PRESENCE", "ONLINE", "HYBRID");
        formatFilter.setClearButtonVisible(true);
        formatFilter.addValueChangeListener(e -> updateList());

        monthFilter = new ComboBox<>("Monat");
        monthFilter.setItems(Month.values());
        monthFilter.setItemLabelGenerator(m -> m.getDisplayName(TextStyle.FULL, Locale.GERMAN));
        monthFilter.setClearButtonVisible(true);
        monthFilter.addValueChangeListener(e -> updateList());

        yearFilter = new ComboBox<>("Jahr");
        int currentYear = ZonedDateTime.now().getYear();
        yearFilter.setItems(currentYear, currentYear + 1, currentYear + 2, currentYear + 3);
        //yearFilter.setValue(currentYear);
        yearFilter.setClearButtonVisible(true);
        yearFilter.addValueChangeListener(e -> updateList());

        resetButton = new Button("Alle Filter löschen", VaadinIcon.ERASER.create());
        resetButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        resetButton.addClickListener(e -> {
            searchField.clear();
            formatFilter.clear();
            monthFilter.clear();
            yearFilter.clear();
        });

        filterBar.add(searchField, formatFilter, monthFilter, yearFilter, resetButton);
        this.add(filterBar);


        grid = new Grid<>(Workshop.class, false);

        // Column  Date
        grid.addColumn(w -> {
            TimeSlot slot = getFirstSlot(w);
            if (slot == null || slot.getEnd() == null) return "-";
            return slot.getEnd().format(DATE_FORMATTER);
        }).setHeader("Datum").setAutoWidth(true);

        // Column  Time
        grid.addColumn(w -> {
            TimeSlot slot = getFirstSlot(w);
            if (slot == null || slot.getStart() == null || slot.getEnd() == null) return "-";
            return slot.getStart().format(TIME_FORMATTER) + " - " + slot.getEnd().format(TIME_FORMATTER);
        }).setHeader("Uhrzeit").setAutoWidth(true);

        grid.addColumn(Workshop::getTitle).setHeader("Titel").setAutoWidth(true);
        grid.addColumn(Workshop::getCategory).setHeader("Kategorie").setAutoWidth(true);
        grid.addColumn(w -> w.getFormat() != null ? w.getFormat().toString() : "")
                .setHeader("Format").setAutoWidth(true);

        //  Column Export
        grid.addComponentColumn(workshop -> {
            HorizontalLayout actions = new HorizontalLayout();

            // Button 1 Calendar Export
            Button exportBtn = new Button(VaadinIcon.CALENDAR.create());
            exportBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
            exportBtn.setTooltipText("Termin exportieren (.ics)");

            StreamResource resource = new StreamResource(
                    workshop.getTitle().replaceAll("\\s+", "_") + ".ics",
                    () -> createIcsContent(workshop)
            );
            Anchor anchor = new Anchor(resource, "");
            anchor.getElement().setAttribute("download", true);
            anchor.add(exportBtn);

            // Button 2 View Participants
            Button peopleBtn = new Button(VaadinIcon.GROUP.create());
            peopleBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
            peopleBtn.setTooltipText("Teilnehmende anzeigen");

            peopleBtn.addClickListener(e ->
                    peopleBtn.getUI().ifPresent(ui ->
                            ui.navigate(WorkshopParticipantsView.class, workshop.getUuid().toString())
                    )
            );

            actions.add(anchor, peopleBtn);
            return actions;
        }).setHeader("Aktion").setAutoWidth(true);

        this.add(grid);
        updateList();
    }

    private void updateList() {
        List<Workshop> data = workshopRepository.findAll();

        List<Workshop> filteredList = data.stream()
                .filter(item -> {
                    // Search
                    String searchTerm = searchField.getValue().toLowerCase();
                    boolean matchesSearch = searchTerm.isEmpty() ||
                            (item.getTitle() != null && item.getTitle().toLowerCase().contains(searchTerm)) ||
                            (item.getCategory() != null && item.getCategory().toLowerCase().contains(searchTerm));

                    // Format
                    String selectedFormat = formatFilter.getValue();
                    boolean matchesFormat = selectedFormat == null ||
                            (item.getFormat() != null &&
                                    item.getFormat().toString().equalsIgnoreCase(selectedFormat));


                    TimeSlot firstSlot = getFirstSlot(item);

                    // Month
                    Month selectedMonth = monthFilter.getValue();
                    boolean matchesMonth = selectedMonth == null ||
                            (firstSlot != null && firstSlot.getEnd() != null && firstSlot.getEnd().getMonth() == selectedMonth);

                    // Year
                    Integer selectedYear = yearFilter.getValue();
                    boolean matchesYear = selectedYear == null ||
                            (firstSlot != null && firstSlot.getEnd() != null && firstSlot.getEnd().getYear() == selectedYear);

                    return matchesSearch && matchesFormat && matchesMonth && matchesYear;
                })
                .collect(Collectors.toList());

        grid.setItems(filteredList);
    }

    // Helper to extract the ICS file content
    private ByteArrayInputStream createIcsContent(Workshop workshop) {
        StringBuilder sb = new StringBuilder();

        TimeSlot slot = getFirstSlot(workshop);
        String start = "";
        String end = "";

        if (slot != null && slot.getStart() != null && slot.getEnd() != null) {
            start = slot.getStart().format(ICS_DATE_FORMATTER);
            end = slot.getEnd().format(ICS_DATE_FORMATTER);
        }

        sb.append("BEGIN:VCALENDAR\n");
        sb.append("VERSION:2.0\n");
        sb.append("PRODID:-//ATEAM//WORKSHOP//DE\n");
        sb.append("BEGIN:VEVENT\n");
        sb.append("UID:").append(workshop.getUuid()).append("\n");
        sb.append("DTSTAMP:").append(start).append("\n"); // Using start as stamp for simplicity
        sb.append("DTSTART:").append(start).append("\n");
        sb.append("DTEND:").append(end).append("\n");
        sb.append("SUMMARY:").append(workshop.getTitle()).append("\n");
        sb.append("DESCRIPTION:").append(workshop.getDescription() != null ? workshop.getDescription() : "").append("\n");
        sb.append("END:VEVENT\n");
        sb.append("END:VCALENDAR\n");

        return new ByteArrayInputStream(sb.toString().getBytes(StandardCharsets.UTF_8));
    }


    private TimeSlot getFirstSlot(Workshop w) {
        if (w.getTimeSlots() != null && !w.getTimeSlots().isEmpty()) {
            return (TimeSlot) w.getTimeSlots().toArray()[0];
        }
        return null;
    }
}