package de.ateam.veranstaltungsmanagement.views.user;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.VaadinSession;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.repository.UserRepository;
import de.ateam.veranstaltungsmanagement.views.base.BaseView;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@Route(value = "profile", layout = MainLayout.class)
public class ProfileView extends BaseView {

    private final UserRepository userRepository;
    private final User currentUser;

    public ProfileView(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.currentUser = VaadinSession.getCurrent().getAttribute(User.class);

        if (currentUser == null) return;

        setSizeFull();
        setPadding(true);
        setAlignItems(Alignment.CENTER); // Centers the profile form

        H2 header = new H2("Mein Profil bearbeiten");

        // 1. Profile Picture Preview
        Image profileImage = new Image();
        profileImage.setWidth("150px");
        profileImage.setHeight("150px");
        profileImage.getStyle().set("border-radius", "50%");
        profileImage.getStyle().set("object-fit", "cover");
        profileImage.getStyle().set("border", "3px solid var(--lumo-primary-color)");

        // Load existing image if available
        if (currentUser.getProfilePicture() != null && currentUser.getProfilePicture().length > 0) {
            StreamResource resource = new StreamResource("avatar.png",
                    () -> new ByteArrayInputStream(currentUser.getProfilePicture()));
            profileImage.setSrc(resource);
        }

        // 2. Image Upload Logic
        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes("image/jpeg", "image/png");
        upload.setDropLabel(new Span("Profilbild hierher ziehen"));

        upload.addSucceededListener(event -> {
            try {
                byte[] bytes = buffer.getInputStream().readAllBytes();
                currentUser.setProfilePicture(bytes);

                // Show temporary preview immediately
                StreamResource resource = new StreamResource("temp", () -> new ByteArrayInputStream(bytes));
                profileImage.setSrc(resource);

                Notification.show("Bild hochgeladen (Speichern zum Übernehmen)");
            } catch (IOException e) {
                Notification.show("Fehler beim Verarbeiten des Bildes");
            }
        });

        //Form Fields (Defined BEFORE the Save Button to fix "Cannot Find Symbol")
        TextField firstName = new TextField("Vorname");
        firstName.setValue(currentUser.getFirstName() != null ? currentUser.getFirstName() : "");
        firstName.setWidth("350px");

        TextField lastName = new TextField("Nachname");
        lastName.setValue(currentUser.getLastName() != null ? currentUser.getLastName() : "");
        lastName.setWidth("350px");

        EmailField email = new EmailField("Email");
        email.setValue(currentUser.getEmail() != null ? currentUser.getEmail() : "");
        email.setWidth("350px");

        //Save Button
        Button saveBtn = new Button("Änderungen speichern", e -> {
            currentUser.setFirstName(firstName.getValue());
            currentUser.setLastName(lastName.getValue());
            currentUser.setEmail(email.getValue());

            userRepository.save(currentUser); // Persists to database
            Notification.show("Profil erfolgreich aktualisiert!");

            // Reload the page to update the sidebar UserProfileCard
            UI.getCurrent().getPage().reload();
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveBtn.setWidth("350px");

        // Add components to the view
        add(header, profileImage, upload, firstName, lastName, email, saveBtn);
    }
}