package de.ateam.veranstaltungsmanagement.views.workshop;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.entity.WorkshopFormat;
import de.ateam.veranstaltungsmanagement.data.repository.WorkshopRepository;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;
import jakarta.annotation.security.PermitAll;

import java.time.Month;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Route(value = "kalender", layout = MainLayout.class)
@PageTitle("Workshop Kalender")
@SpringComponent
@UIScope
@PermitAll
public class WorkshopKalenderView extends VerticalLayout {

    private final WorkshopRepository workshopRepository;

    private Grid<Workshop> grid;
    private TextField searchField;
    private ComboBox<String> formatFilter;

    private ComboBox<Month> monthFilter;
    private ComboBox<Integer> yearFilter;
    private Button resetButton;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public WorkshopKalenderView(WorkshopRepository workshopRepository) {
        this.workshopRepository = workshopRepository;

        this.setSizeFull();
        this.setPadding(true);
        this.setSpacing(true);

        this.add(new H2("Workshop Kalender"));

        // filter bar
        HorizontalLayout filterBar = new HorizontalLayout();
        filterBar.setWidthFull();
        filterBar.setAlignItems(Alignment.BASELINE);

        //  Search bar
        searchField = new TextField("Suche");
        searchField.setPlaceholder("  ");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> updateList());

        //  Format Filter
        formatFilter = new ComboBox<>("Format");
        formatFilter.setItems("PRESENCE", "ONLINE", "HYBRID");
        formatFilter.setClearButtonVisible(true); // <--- THIS ALLOWS YOU TO CLEAR IT
        formatFilter.addValueChangeListener(e -> updateList());

        //  Month Filter
        monthFilter = new ComboBox<>("Monat");
        monthFilter.setItems(Month.values());
        monthFilter.setItemLabelGenerator(m -> m.getDisplayName(TextStyle.FULL, Locale.GERMAN));
        monthFilter.setClearButtonVisible(true);
        monthFilter.addValueChangeListener(e -> updateList());

        // Year Filter
        yearFilter = new ComboBox<>("Jahr");
        int currentYear = ZonedDateTime.now().getYear();
        yearFilter.setItems(currentYear, currentYear + 1, currentYear + 2, currentYear + 3);
        yearFilter.setValue(currentYear);
        yearFilter.setClearButtonVisible(true);
        yearFilter.addValueChangeListener(e -> updateList());

        //  Reset Button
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

        grid.addColumn(w -> w.getDate() != null ? w.getDate().format(DATE_FORMATTER) : "")
                .setHeader("Datum")
                .setAutoWidth(true);

        grid.addColumn(w -> {
            if (w.getStartDateTime() == null || w.getEndDateTime() == null) return "";
            return w.getStartDateTime().format(TIME_FORMATTER) + " - " + w.getEndDateTime().format(TIME_FORMATTER);
        }).setHeader("Uhrzeit").setAutoWidth(true);

        grid.addColumn(Workshop::getTitle).setHeader("Titel").setAutoWidth(true);
        grid.addColumn(Workshop::getCategory).setHeader("Kategorie").setAutoWidth(true);

        grid.addColumn(w -> w.getFormatEnum() != null ? w.getFormatEnum().toString() : "")
                .setHeader("Format")
                .setAutoWidth(true);

        this.add(grid);

        updateList();
    }

    private void updateList() {
        // dummy data
        List<Workshop> dummyData = new ArrayList<>();

        Workshop w1 = new Workshop();
        w1.setTitle("Projektmanagement ");
        w1.setCategory("Soft Skills");
        w1.setDate(ZonedDateTime.now().plusDays(5));
        w1.setStartDateTime(ZonedDateTime.now().plusDays(5).withHour(10).withMinute(0));
        w1.setEndDateTime(ZonedDateTime.now().plusDays(5).withHour(16).withMinute(0));
        w1.setFormatEnum(WorkshopFormat.ONLINE);
        dummyData.add(w1);

        Workshop w2 = new Workshop();
        w2.setTitle(" Java ");
        w2.setCategory("IT-Kompetenz");
        w2.setDate(ZonedDateTime.now().plusMonths(1));
        w2.setStartDateTime(ZonedDateTime.now().plusMonths(1).withHour(9).withMinute(0));
        w2.setEndDateTime(ZonedDateTime.now().plusMonths(1).withHour(17).withMinute(0));
        w2.setFormatEnum(WorkshopFormat.PRESENCE);
        dummyData.add(w2);

        Workshop w3 = new Workshop();
        w3.setTitle("Teamführung 101");
        w3.setCategory("Führung");
        w3.setDate(ZonedDateTime.now().plusYears(1));
        w3.setStartDateTime(ZonedDateTime.now().plusYears(1).withHour(13).withMinute(0));
        w3.setEndDateTime(ZonedDateTime.now().plusYears(1).withHour(15).withMinute(0));
        w3.setFormatEnum(WorkshopFormat.HYBRID);
        dummyData.add(w3);

        // filter
        List<Workshop> filteredList = dummyData.stream()
                .filter(item -> {
                    // Search
                    String searchTerm = searchField.getValue().toLowerCase();
                    boolean matchesSearch = searchTerm.isEmpty() ||
                            (item.getTitle() != null && item.getTitle().toLowerCase().contains(searchTerm)) ||
                            (item.getCategory() != null && item.getCategory().toLowerCase().contains(searchTerm));

                    //  Format
                    String selectedFormat = formatFilter.getValue();
                    boolean matchesFormat = selectedFormat == null ||
                            (item.getFormatEnum() != null &&
                                    item.getFormatEnum().toString().equalsIgnoreCase(selectedFormat));

                    //  Month
                    Month selectedMonth = monthFilter.getValue();
                    boolean matchesMonth = selectedMonth == null ||
                            (item.getDate() != null && item.getDate().getMonth() == selectedMonth);

                    //  Year
                    Integer selectedYear = yearFilter.getValue();
                    boolean matchesYear = selectedYear == null ||
                            (item.getDate() != null && item.getDate().getYear() == selectedYear);

                    return matchesSearch && matchesFormat && matchesMonth && matchesYear;
                })
                .collect(Collectors.toList());

        grid.setItems(filteredList);
    }
}