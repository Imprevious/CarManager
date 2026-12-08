
package com.carmanager.view;

import com.carmanager.repository.CarRepository;
import com.carmanager.repository.DriversRepository;
import com.carmanager.repository.TripRepository;
import com.carmanager.repository.MaintenanceRepository;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.ChartType;
import com.vaadin.flow.component.charts.model.DataSeries;
import com.vaadin.flow.component.charts.model.DataSeriesItem;
import com.vaadin.flow.component.charts.model.style.SolidColor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Route(value = "", layout = MainLayout.class)
@PageTitle("CarManager")
public class MainView extends VerticalLayout {

    public MainView(CarRepository carRepository, DriversRepository driversRepository,
            TripRepository tripRepository, MaintenanceRepository maintenanceRepository)
    {
        addClassName("main-view");
        setAlignItems(Alignment.CENTER);

        // Заголовок страницы
        Paragraph subtitle = new Paragraph(
                "Управление автопарком"
        );
        subtitle.addClassName("main-title");

        // Описание
        Paragraph description = new Paragraph(
                "Система учёта автомобильного транспорта предприятия"
        );
        description.addClassName("main-description");

        // Линия
        Div accentLine = new Div();
        accentLine.addClassName("main-accent-line");

        // Статистика из бд
        int carsCount = carRepository.countCars();
        int driversCount = driversRepository.countDrivers();
        int tripsCount = tripRepository.countTrips();
        BigDecimal totalCost = maintenanceRepository.getTotalCost();

        // Карточки статистики
        VerticalLayout carsCard = createCard("Всего автомобилей", String.valueOf(carsCount));
        VerticalLayout driversCard = createCard("Всего водителей", String.valueOf(driversCount));
        VerticalLayout tripsCard = createCard("Всего поездок", String.valueOf(tripsCount));
        VerticalLayout maintenanceCard = createCard("Расходы на ТО", totalCost.toPlainString() + " ₽");

        // Объединяет карточки в сетку
        Div dashboard = new Div(
                carsCard,
                driversCard,
                tripsCard,
                maintenanceCard
        );
        dashboard.addClassName("dashboard");

        // Создает горизонтальную панель навигации
        HorizontalLayout navigation = new HorizontalLayout();

        navigation.setSpacing(false);
        navigation.setPadding(false);
        navigation.setJustifyContentMode(
                FlexComponent.JustifyContentMode.CENTER
        );
        navigation.addClassName("main-navigation");

        // Кнопки перехода между разделами
        Button carsButton = createNavigationButton("Автомобили", "cars");
        Button brandsButton = createNavigationButton("Марки", "brands");
        Button driversButton = createNavigationButton("Водители", "drivers");
        Button tripsButton = createNavigationButton("Поездки", "trips");
        Button maintenanceButton = createNavigationButton("Техобслуживание", "maintenance");
        Chart brandsChart = createBrandsChart(carRepository);
        // Кнопки в панель навигации
        navigation.add(carsButton, brandsButton, driversButton, tripsButton, maintenanceButton);

      // Добавляет элементы на главную страницу
     add(subtitle, description, accentLine, dashboard, navigation, brandsChart);
    }

    // Создает карточку статистики
    private VerticalLayout createCard( String label, String value) {

        VerticalLayout card = new VerticalLayout();

        H2 valueText = new H2(value);
        Paragraph labelText = new Paragraph(label);

        card.addClassName("dashboard-card");
        valueText.addClassName("dashboard-value");
        labelText.addClassName("dashboard-label");

        // Настраивает расположение содержимого
        card.setPadding(true);
        card.setSpacing(false);

        card.setAlignItems(Alignment.CENTER);
        card.setJustifyContentMode(
                JustifyContentMode.CENTER
        );

        card.add(valueText, labelText);

        return card;
    }

    // Кнопка перехода в раздел приложения
    private Button createNavigationButton(String text, String route) {

        Button button = new Button(text);
        button.addClassName("navigation-button");

        // Переход на выбранную страницу
        button.addClickListener(event ->
                UI.getCurrent().navigate(route)
        );

        return button;
    }
    // Создает круговую диаграмму машин
    private Chart createBrandsChart(CarRepository carRepository) {

        Chart chart = new Chart(ChartType.PIE);

        chart.setWidth("600px");
        chart.setHeight("400px");
        chart.getConfiguration().getChart().setBackgroundColor(new SolidColor("#22212E"));

        chart.getConfiguration().setTitle("Автомобили по маркам");
        chart.getConfiguration().getTitle().getStyle().setColor(new SolidColor("#C4B5FD"));

        // Получает данные из базы данных
        List<Map<String, Object>> carsByBrand = carRepository.countCarsByBrand();

        DataSeries series = new DataSeries("Количество автомобилей");

        // Формирует элементы диаграммы
        for (Map<String, Object> row : carsByBrand) {

            String brand = row.get("BRAND").toString();
            Number count = (Number) row.get("CAR_COUNT");

            DataSeriesItem item = new DataSeriesItem();

            item.setName(brand);
            item.setY(count);

            series.add(item);
        }

        chart.getConfiguration().addSeries(series);

        return chart;
    }
}
