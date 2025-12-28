package de.ateam.veranstaltungsmanagement.views.base;

import com.vaadin.flow.server.VaadinSession;
import java.util.Locale;
import java.util.ResourceBundle;

public interface Translatable {

    default String getTranslation(String key) {
        Locale locale = (Locale) VaadinSession.getCurrent().getAttribute("myLocale");
        if (locale == null) locale = Locale.GERMAN;

        try {
            return ResourceBundle.getBundle("messages", locale).getString(key);
        } catch (Exception e) {
            return "!" + key + "!";
        }
    }
}