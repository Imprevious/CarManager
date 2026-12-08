
package com.carmanager.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.icon.Icon;

@CssImport("./styles.css")
public class MainLayout extends AppLayout {


    public MainLayout() {

        // Создаёт название приложения
        H2 title = new H2("CarManager");

        title.getStyle()
                .set("margin", "0")
                .set("font-size", "40px")
                .set("color", "#C4B5FD");

        // Создаёт иконку главной страницы
        Icon homeIcon = VaadinIcon.HOME.create();

        homeIcon.getStyle()
                .set("color", "#C4B5FD")
                .set("width", "25px")
                .set("height", "25px");

        // Объединяет иконку и название приложения
        HorizontalLayout logo = new HorizontalLayout(title, homeIcon);

        logo.setAlignItems(
                HorizontalLayout.Alignment.CENTER
        );

        logo.setSpacing(true);

        // Создаёт ссылку на главную страницу
        Anchor homeLink = new Anchor("", logo);

        homeLink.addClassName("home-link");

        homeLink.getStyle()
                .set("text-decoration", "none")
                .set("margin", "20px 30px")
                .set("cursor", "pointer");

        addToNavbar(homeLink);
    }
}
