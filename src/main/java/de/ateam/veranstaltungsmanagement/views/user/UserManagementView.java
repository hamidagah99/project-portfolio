package de.ateam.veranstaltungsmanagement.views.user;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Route;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import de.ateam.veranstaltungsmanagement.views.base.BaseView;

@Route(value = "users", layout = de.ateam.veranstaltungsmanagement.views.base.MainLayout.class)
public class UserManagementView extends BaseView {

    private final UserRepository userRepository;
    private final Grid<User> grid = new Grid<>(User.class, false);

    public UserManagementView(UserRepository userRepository) {
        this.userRepository = userRepository;
        setSizeFull();
        setPadding(true);

        add(new H2("Benutzerverwaltung"));

        // Toolbar
        TextField search = new TextField();
        search.setPlaceholder("Suche...");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> updateGrid(e.getValue()));

        Button addBtn = new Button("Nutzer hinzufügen", VaadinIcon.PLUS.create(), e -> editUser(new User()));
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        add(new HorizontalLayout(search, addBtn), grid);

        // Grid Columns
        grid.addColumn(User::getLastName).setHeader("Nachname").setSortable(true);
        grid.addColumn(User::getFirstName).setHeader("Vorname").setSortable(true);
        grid.addColumn(User::getEmail).setHeader("Email").setAutoWidth(true);
        grid.addComponentColumn(user -> {
            HorizontalLayout actions = new HorizontalLayout();

            Button edit = new Button(VaadinIcon.EDIT.create(), e -> editUser(user));
            Button delete = new Button(VaadinIcon.TRASH.create(), e -> deleteUser(user));
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);

            actions.add(edit, delete);
            return actions;
        }).setHeader("Aktionen");

        updateGrid("");
    }

    private void updateGrid(String filter) {
        grid.setItems(userRepository.findAll().stream()
                .filter(u -> u.getEmail().toLowerCase().contains(filter.toLowerCase()) ||
                        u.getLastName().toLowerCase().contains(filter.toLowerCase()))
                .toList());
    }

    private void editUser(User user) {
        new de.ateam.veranstaltungsmanagement.views.user.UserEditDialog(userRepository, user, () -> updateGrid("")).open();
    }

    private void deleteUser(User user) {
        ConfirmDialog dialog = new ConfirmDialog("Nutzer löschen?",
                "Möchten Sie " + user.getEmail() + " wirklich unwiderruflich löschen?",
                "Löschen", e -> {
            userRepository.delete(user);
            updateGrid("");
        });
        dialog.setConfirmButtonTheme("error primary");
        dialog.setCancelable(true);
        dialog.open();
    }
}