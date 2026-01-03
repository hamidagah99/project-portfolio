package de.ateam.veranstaltungsmanagement.views.auth;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.enums.Affiliation;
import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;
import de.ateam.veranstaltungsmanagement.views.base.BaseView;
import de.ateam.veranstaltungsmanagement.views.landing.DashboardView;

@Menu(order = 10, icon = "vaadin:clipboard-user", title = "Register")
@Route("auth/register")
@PageTitle("Register")
public class RegisterView extends BaseView {

    public RegisterView(AuthService authService, UserRepository userRepository) {
        setId("registerView");

        this.setSizeFull();
        this.setJustifyContentMode(JustifyContentMode.CENTER);
        this.setAlignItems(FlexComponent.Alignment.CENTER);

        Div box = new Div();
        box.setText(getTranslation("register.title"));
        box.getStyle().set("padding", "20px");
        box.getStyle().set("background", "#f0f0f0");
        box.getStyle().set("border-radius", "8px");

        this.add(box);

        TextField title = new TextField("Titel");

        TextField firstName = new TextField(getTranslation("register.field.firstName"));
        firstName.setRequiredIndicatorVisible(true);

        TextField lastName = new TextField(getTranslation("register.field.lastName"));
        lastName.setRequiredIndicatorVisible(true);

        TextField email = new TextField(getTranslation("login.field.email"));
        email.setRequiredIndicatorVisible(true);

        TextField phone = new TextField(getTranslation("register.field.phone"));
        phone.setAllowedCharPattern("[0-9()+]");

        PasswordField password = new PasswordField(getTranslation("register.field.password"));
        password.setRequiredIndicatorVisible(true);

        PasswordField confirmPassword = new PasswordField(getTranslation("register.field.confirmPassword"));
        confirmPassword.setRequiredIndicatorVisible(true);

        ComboBox<Affiliation> affiliation = new ComboBox<>(getTranslation("register.field.affiliation"));
        affiliation.setRequiredIndicatorVisible(true);
        affiliation.setItems(Affiliation.values());
        affiliation.setItemLabelGenerator(Affiliation::getLabel);

        TextField company = new TextField(getTranslation("register.field.company"));

        Binder<User> binder = new Binder<>(User.class);
        User user = new User();

        binder.forField(title).bind(User::getTitle, User::setTitle);

        binder.forField(firstName)
                .withValidator(name -> name != null && !name.isEmpty(),
                        getTranslation("register.error.firstNameLength"))
                .bind(User::getFirstName, User::setFirstName);

        binder.forField(lastName)
                .withValidator(name -> name != null && !name.isEmpty(),
                        getTranslation("register.error.lastNameLength"))
                .bind(User::getLastName, User::setLastName);

        binder.forField(email)
                .withValidator(mail -> mail != null && !mail.isEmpty() && mail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"), getTranslation("register.error.emailInvalid"))
                .withValidator(mail -> userRepository.getUserByEmail(email.getValue()) == null, getTranslation("register.error.emailExists"))
                .bind(User::getEmail, User::setEmail);

        binder.forField(phone)
                .withValidator(phoneNumber -> phoneNumber.isEmpty() || phoneNumber.matches("^\\+?[0-9]{5,18}$"), getTranslation("register.error.phoneInvalid"))
                .bind(User::getPhone, User::setPhone);

        binder.forField(affiliation)
                .asRequired(getTranslation("register.error.affiliationRequired"))
                .bind(User::getAffiliation, User::setAffiliation);

        binder.forField(company).bind(User::getCompany, User::setCompany);

        binder.forField(password)
                .withValidator(pw -> pw.length() >= 12, getTranslation("register.error.passwordLength"))
                .asRequired(getTranslation("register.error.passwordRequired"))
                .bind(User::getArgon2hash, User::setArgon2hash);

        binder.forField(confirmPassword)
                .withValidator(confPw -> confPw.length() >= 12, getTranslation("register.error.passwordLength"))
                .withValidator(confPw -> confPw.equals(password.getValue()), getTranslation("register.error.passwordMismatch"))
                .asRequired(getTranslation("register.error.confirmPasswordRequired"))
                .bind(userObj -> "", (userObj, s) -> {});

        Button submitButton = new Button(getTranslation("register.button.submit"), event -> {
            if (binder.validate().isOk()) {
                binder.writeBeanIfValid(user);
                authService.register(user);
                try {
                    authService.authenticate(user.getEmail(), password.getValue());
                    UI.getCurrent().navigate("dashboard");
                } catch (AuthService.AuthException ignored) {}
            }
        });
        submitButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submitButton.getElement().setAttribute("autofocus", "true");
        submitButton.addClickShortcut(Key.ENTER);

        Button switchToLogin = new Button("Login instead?", e -> UI.getCurrent().navigate(LoginView.class));

        FormLayout registerForm = new FormLayout();

        if (authService.getUserRepositoryCount() == 0) {
            Div important = new Div();
            important.setText(getTranslation("register.admin.warning"));
            important.getStyle()
                    .set("padding", "12px")
                    .set("border-radius", "6px")
                    .set("background-color", "var(--lumo-error-color-10pct)")
                    .set("color", "var(--lumo-error-text-color)")
                    .set("font-weight", "600");

            registerForm.setColspan(important, 2);
            registerForm.add(important);
        }

        registerForm.addFormRow(title);
        registerForm.addFormRow(firstName, lastName);
        registerForm.addFormRow(email, phone);
        registerForm.addFormRow(affiliation, company);
        registerForm.addFormRow(password, confirmPassword);

        HorizontalLayout footer = new HorizontalLayout(switchToLogin, submitButton);
        footer.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        footer.setWidthFull();
        footer.getStyle().set("padding-top", "10px");

        registerForm.setColspan(footer, 2);
        registerForm.add(footer);

        registerForm.setAutoResponsive(true);

        box.add(registerForm);

        if (VaadinSession.getCurrent().getAttribute(User.class) != null) {
            LogoutConfirmDialog logoutConfirmDialog = new LogoutConfirmDialog(authService);
            logoutConfirmDialog.confirmButton.addClickListener(e -> {logoutConfirmDialog.close(); authService.logout();});
            logoutConfirmDialog.cancelButton.addClickListener(e -> {logoutConfirmDialog.close(); UI.getCurrent().navigate(DashboardView.class);});
            logoutConfirmDialog.open();
        }
    }
}
