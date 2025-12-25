package de.ateam.veranstaltungsmanagement.views.base;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.server.VaadinSession;

import java.util.Locale;
import java.util.ResourceBundle;


public class BaseView extends VerticalLayout {

    public String getTranslation(String key) {
        Locale locale = (Locale) VaadinSession.getCurrent().getAttribute("myLocale");

        // Default to German
        if (locale == null) {
            locale = Locale.GERMAN;
        }


        try {
            ResourceBundle bundle = ResourceBundle.getBundle("messages", locale);
            return bundle.getString(key);
        } catch (Exception e) {
            return "!" + key + "!";
        }
    }
}