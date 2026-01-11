package de.ateam.veranstaltungsmanagement.views.landing;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.card.CardVariant;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.contextmenu.SubMenu;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import de.ateam.veranstaltungsmanagement.data.entity.File;
import de.ateam.veranstaltungsmanagement.data.entity.User;
import de.ateam.veranstaltungsmanagement.data.entity.Workshop;
import de.ateam.veranstaltungsmanagement.data.enums.WorkshopParticipantStatus;
import de.ateam.veranstaltungsmanagement.data.enums.WorkshopStatus;
import de.ateam.veranstaltungsmanagement.data.service.AuthService;
import de.ateam.veranstaltungsmanagement.data.service.FileService;
import de.ateam.veranstaltungsmanagement.data.service.WorkshopService;
import de.ateam.veranstaltungsmanagement.views.auth.LoginView;
import de.ateam.veranstaltungsmanagement.views.auth.RegisterView;
import de.ateam.veranstaltungsmanagement.views.base.BaseView;
import de.ateam.veranstaltungsmanagement.views.base.MainLayout;
import de.ateam.veranstaltungsmanagement.views.workshop.WorkshopsView;

import java.util.List;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Landing")
public class LandingView extends BaseView implements BeforeEnterObserver {
    private final AuthService authService;
    private final WorkshopService workshopService;
    private final FileService fileService;

    LandingView(AuthService authService, WorkshopService workshopService, FileService fileService) {
        this.authService = authService;
        this.workshopService = workshopService;
        this.fileService = fileService;

        setWidthFull();
        setPadding(true);
        setSpacing(true);

        add(
                createHeroSection(),
                createInfoSection(),
                createWorkshopSection(),
                createCallToAction()
        );
    }

    private Component createHeroSection() {
        VerticalLayout hero = new VerticalLayout();
        hero.setAlignItems(Alignment.CENTER);
        hero.setPadding(true);

        hero.add(
                new H1(getTranslation("landing.page.title")),
                new Paragraph(getTranslation("landing.page.description"))
        );

        return hero;
    }

    private Component createWorkshopSection() {
        VerticalLayout section = new VerticalLayout();
        section.setWidthFull();

        Div grid = new Div();
        grid.addClassName("workshop-grid");
        grid.getStyle().set("display", "grid");
        grid.getStyle().set("grid-template-columns", "repeat(auto-fit, minmax(300px, 1fr))");
        grid.getStyle().set("gap", "1rem");
        grid.setWidthFull();
        List<Workshop> workshops = workshopService.findByStatusWithTimeSlots(WorkshopStatus.PUBLISHED);

        workshops.stream().limit(4).forEach(workshop -> grid.add(createWorkshopCard(workshop)));

        if (workshops.size() > 4) {
            Card moreWorkshops = new Card();
            moreWorkshops.setTitle(getTranslation("landing.workshops.more.title"));
            moreWorkshops.add(new Paragraph(getTranslation("landing.workshops.more.description")));
            moreWorkshops.addThemeVariants(CardVariant.LUMO_ELEVATED, CardVariant.LUMO_COVER_MEDIA);
            moreWorkshops.setMedia(new Image("https://placehold.co/600x400?text=" + getTranslation("landing.workshops.more.title"), getTranslation("landing.workshops.more.title")));
            User user = VaadinSession.getCurrent().getAttribute(User.class);

            HorizontalLayout footer = new HorizontalLayout();
            footer.setAlignItems(Alignment.END);
            footer.setJustifyContentMode(JustifyContentMode.END);
            footer.setWidthFull();

            if (user != null) {
                Button enroll = new Button(getTranslation("landing.workshops.more.title"), e -> UI.getCurrent().navigate(WorkshopsView.class));
                enroll.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                footer.add(enroll);
            } else {
                footer.add(createMenuButton(getTranslation("landing.workshops.more.title")));
            }

            moreWorkshops.addToFooter(footer);

            grid.add(moreWorkshops);
        }

        if (!workshops.isEmpty()) {
            section.add(new H2(getTranslation("landing.workshops.title")));
            section.add(grid);
        }
        return section;
    }

    private Component createParticipantBadge(Workshop workshop) {
        int currentParticipants = workshopService.getCurrentParticipants(workshop);

        String text = "";
        switch (getStatus(workshop)) {
            case NEEDED -> text = (workshop.getMinParticipants() - currentParticipants) + " " + getTranslation("landing.workshops.badge.needed");
            case AVAILABLE -> text = (workshop.getMaxParticipants() - currentParticipants) + " " + getTranslation("landing.workshops.badge.available");
            case FULL -> text = getTranslation("landing.workshops.badge.full");
        }
        Span badge = new Span(text);

        Icon badgeIcon = new Icon(VaadinIcon.INFO_CIRCLE_O);
        badgeIcon.setSize("14px");
        badgeIcon.getStyle().set("margin", "4px 0px 0px 4px");
        badge.add(badgeIcon);

        String detailText = "";
        switch (getStatus(workshop)) {
            case NEEDED -> detailText = (workshop.getMinParticipants() - currentParticipants) + " " + getTranslation("landing.workshops.badge.needed.description");
            case AVAILABLE -> detailText = (workshop.getMaxParticipants() - currentParticipants) + " " + getTranslation("landing.workshops.badge.available.description");
            case FULL -> detailText = getTranslation("landing.workshops.badge.full.description");
        }
        Tooltip.forComponent(badge).withText(detailText).setFocusDelay(0);
        badge.getElement().getThemeList().add("badge " + getStatusTheme(workshop));

        return badge;
    }

    private Component createEnrollButton(Workshop workshop) {
        User user = VaadinSession.getCurrent().getAttribute(User.class);

        if (user != null) {
            Button enroll = new Button(
                    getStatus(workshop) == WorkshopParticipantStatus.FULL
                            ? getTranslation("landing.workshops.button.waitlist")
                            : getTranslation("landing.workshops.button.enroll"),
                    e -> workshopService.addParticipant(workshop.getUuid(), user)
            );
            enroll.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            return enroll;
        }

        return createMenuButton(getTranslation("landing.workshops.button.enroll"));
    }

    private MenuBar createMenuButton(String text) {
        MenuBar menu = new MenuBar();
        menu.addThemeVariants(MenuBarVariant.LUMO_PRIMARY);

        MenuItem enroll = menu.addItem(text);
        SubMenu sub = enroll.getSubMenu();

        sub.addItem(getTranslation("landing.workshops.button.login"), e -> UI.getCurrent().navigate(LoginView.class));
        sub.addItem(getTranslation("landing.workshops.button.register"), e -> UI.getCurrent().navigate(RegisterView.class));

        return menu;
    }

    private Component createWorkshopCard(Workshop workshop) {

        Card card = new Card();
        card.addThemeVariants(CardVariant.LUMO_COVER_MEDIA, CardVariant.LUMO_ELEVATED);
        card.setMaxHeight("500px");

        Image image;
        File imageFile = workshop.getImage();
        if (imageFile != null) {
            image = new Image(fileService.getFileStream(workshop.getImage().getUuid()), workshop.getTitle());
        } else {
            image = new Image("https://placehold.co/600x400?text=" + workshop.getTitle(), workshop.getTitle());
        }

        card.setMedia(image);
        card.setTitle(workshop.getTitle());
        card.setHeaderSuffix(createParticipantBadge(workshop));

        Scroller descriptionScroller = new Scroller(
                new Paragraph(workshop.getDescription())
        );
        card.add(descriptionScroller);

        HorizontalLayout footer = new HorizontalLayout();
        Component enrollButton = createEnrollButton(workshop);
        footer.add(enrollButton);
        footer.setAlignItems(Alignment.END);
        footer.setJustifyContentMode(JustifyContentMode.END);
        footer.setWidthFull();
        card.addToFooter(footer);

        return card;
    }

    private WorkshopParticipantStatus getStatus(Workshop workshop) {
        int currentParticipants = workshopService.getCurrentParticipants(workshop);

        if (currentParticipants < workshop.getMinParticipants()) {
            return WorkshopParticipantStatus.NEEDED;
        }
        if (currentParticipants < workshop.getMaxParticipants()) {
            return WorkshopParticipantStatus.AVAILABLE;
        }
        return WorkshopParticipantStatus.FULL;
    }

    private String getStatusTheme(Workshop item) {
        return switch (getStatus(item)) {
            case WorkshopParticipantStatus.NEEDED -> "warning";
            case WorkshopParticipantStatus.AVAILABLE -> "success";
            case WorkshopParticipantStatus.FULL -> "error";
        };
    }

    private Component createCallToAction() {
        VerticalLayout cta = new VerticalLayout();
        cta.setAlignItems(Alignment.CENTER);
        cta.setPadding(true);

        Button register = new Button(getTranslation("landing.cta.register"),
                e -> UI.getCurrent().navigate(RegisterView.class));

        register.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);

        cta.add(
                new H2(getTranslation("landing.cta.title")),
                new Paragraph(getTranslation("landing.cta.description")),
                register
        );

        return cta;
    }

    private Component createInfoSection() {
        HorizontalLayout info = new HorizontalLayout();
        info.setJustifyContentMode(JustifyContentMode.CENTER);
        info.setAlignItems(Alignment.STRETCH);
        info.setWidthFull();
        info.setSpacing(true);
        info.setWrap(true);

        info.add(
                createInfoCard(
                        getTranslation("landing.info.title"), // "Create an Account"
                        getTranslation("landing.info.description") // "Sign up to manage your enrollments and track your learning progress."
                ),
                createInfoCard(
                        getTranslation("landing.info.title2"), // "Enroll in Workshops"
                        getTranslation("landing.info.description2") // "Choose from a variety of technical and professional workshops."
                ),
                createInfoCard(
                        getTranslation("landing.info.title3"), // "Earn Certificates"
                        getTranslation("landing.info.description3") // "Receive official certificates after successful participation."
                )
        );

        return info;
    }

    private Component createInfoCard(String title, String text) {
        Card card = new Card();
        card.setTitle(title);
        card.add(new Paragraph(text));
        return card;
    }



    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
        if (authService.getUserRepositoryCount() == 0) {
            beforeEnterEvent.forwardTo(RegisterView.class);
        }
    }
}