package de.ateam.base.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.router.Layout;

@Layout
public final class MainLayout extends AppLayout {

    private Div header;
    private SideNav nav;

    public MainLayout() {
        // Kein Layout, Drawer oder Header wird hinzugefügt
    }


    public void hideLayout() {
        // intentionally empty
    }

    public void showLayout() {
        // intentionally empty
    }
}
