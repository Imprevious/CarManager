
package com.carmanager.view;

import com.carmanager.repository.CarRepository;
import com.carmanager.repository.DriversRepository;
import com.carmanager.repository.TripRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Route(value = "trips", layout = MainLayout.class)
@PageTitle("Поездки | CarManager")
public class TripsView extends VerticalLayout {

    public TripsView(
            TripRepository repository,
            CarRepository carRepository,
            DriversRepository driversRepository)  {

        H2 title = new H2("Поездки");
        title.addClassName("main-title");

        Grid<Map<String, Object>> grid = new Grid<>();

        grid.addColumn(trip -> trip.get("ID"))
                .setHeader("ID");

        grid.addColumn(trip -> trip.get("CAR"))
                .setHeader("Автомобиль");

        grid.addColumn(trip -> trip.get("LICENSE_PLATE"))
                .setHeader("Госномер");

        grid.addColumn(trip -> trip.get("DRIVER"))
                .setHeader("Водитель");

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd.MM.yyyy");

        grid.addColumn(trip -> {
            Object date = trip.get("TRIP_DATE");

            if (date == null) {
                return "";
            }

            if (date instanceof java.sql.Timestamp timestamp) {
                return timestamp.toLocalDateTime()
                        .format(formatter);
            }

            if (date instanceof java.sql.Date sqlDate) {
                return sqlDate.toLocalDate()
                        .format(formatter);
            }

            if (date instanceof LocalDateTime localDateTime) {
                return localDateTime.format(formatter);
            }

            return date.toString();
        }).setHeader("Дата поездки");

        grid.addColumn(trip -> trip.get("DISTANCE"))
                .setHeader("Расстояние, км");


        // Добавляет столбец с кнопками управления поездками
        grid.addComponentColumn(trip -> {

            // Создаёт кнопку редактирования поездки
            Button editButton = new Button("Изменить");

            editButton.addClickListener(event -> {

                // Создаёт диалоговое окно редактирования
                Dialog dialog = new Dialog();
                dialog.setHeaderTitle("Редактирование поездки");

                // Получает список автомобилей из базы данных
                List<Map<String, Object>> editCars =
                        carRepository.findAll();

                ComboBox<Map<String, Object>> editCar =
                        new ComboBox<>("Автомобиль");

                editCar.setItems(editCars);
                editCar.setItemLabelGenerator(car ->
                        car.get("BRAND") + " " +
                                car.get("MODEL") + " (" +
                                car.get("LICENSE_PLATE") + ")"
                );

                // Устанавливает текущий автомобиль поездки
                Long currentCarId =
                        ((Number) trip.get("CAR_ID")).longValue();

                editCars.stream()
                        .filter(car ->
                                ((Number) car.get("ID")).longValue()
                                        == currentCarId)
                        .findFirst()
                        .ifPresent(editCar::setValue);

                // Получает список водителей из базы данных
                List<Map<String, Object>> editDrivers =
                        driversRepository.findAll();

                ComboBox<Map<String, Object>> editDriver =
                        new ComboBox<>("Водитель");

                editDriver.setItems(editDrivers);
                editDriver.setItemLabelGenerator(driver ->
                        driver.get("FULL_NAME").toString()
                );

                // Устанавливает текущего водителя поездки
                Long currentDriverId =
                        ((Number) trip.get("DRIVER_ID")).longValue();

                editDrivers.stream()
                        .filter(driver ->
                                ((Number) driver.get("ID")).longValue()
                                        == currentDriverId)
                        .findFirst()
                        .ifPresent(editDriver::setValue);

                // Создаёт поле даты с текущим значением
                DatePicker editDate =
                        new DatePicker("Дата поездки");

                Object tripDate = trip.get("TRIP_DATE");

                if (tripDate instanceof java.sql.Timestamp timestamp) {
                    editDate.setValue(
                            timestamp.toLocalDateTime().toLocalDate()
                    );
                } else if (tripDate instanceof java.sql.Date sqlDate) {
                    editDate.setValue(sqlDate.toLocalDate());
                } else if (tripDate instanceof LocalDateTime dateTime) {
                    editDate.setValue(dateTime.toLocalDate());
                } else if (tripDate instanceof LocalDate date) {
                    editDate.setValue(date);
                }

                // Создаёт поле расстояния с текущим значением
                IntegerField editDistance =
                        new IntegerField("Расстояние, км");

                editDistance.setMin(1);
                editDistance.setValue(
                        ((Number) trip.get("DISTANCE")).intValue()
                );

                // Размещает поля в диалоговом окне
                dialog.add(new VerticalLayout(
                        editCar,
                        editDriver,
                        editDate,
                        editDistance
                ));

                // Создаёт кнопку сохранения изменений
                Button saveButton = new Button("Сохранить", saveEvent -> {

                    Map<String, Object> selectedCar =
                            editCar.getValue();

                    Map<String, Object> selectedDriver =
                            editDriver.getValue();

                    LocalDate date = editDate.getValue();
                    Integer distance = editDistance.getValue();

                    // Проверяет заполнение обязательных полей
                    if (selectedCar == null ||
                            selectedDriver == null ||
                            date == null ||
                            distance == null) {

                        Notification.show("Заполните все поля");
                        return;
                    }

                    // Проверяет корректность расстояния
                    if (distance <= 0) {
                        Notification.show(
                                "Расстояние должно быть больше нуля"
                        );
                        return;
                    }

                    // Получает идентификаторы записей
                    Long id =
                            ((Number) trip.get("ID")).longValue();

                    Long carId =
                            ((Number) selectedCar.get("ID")).longValue();

                    Long driverId =
                            ((Number) selectedDriver.get("ID")).longValue();

                    try {
                        // Сохраняет изменения в базе данных
                        repository.update(
                                id, carId, driverId, date, distance
                        );

                        // Обновляет таблицу после сохранения
                        grid.setItems(repository.findAll());

                        dialog.close();
                        Notification.show("Поездка успешно обновлена");

                    } catch (DataIntegrityViolationException e) {
                        Notification.show(
                                "Не удалось сохранить изменения поездки"
                        );
                    }
                });

                saveButton.addThemeVariants(
                        ButtonVariant.LUMO_PRIMARY
                );

                // Создаёт кнопку отмены редактирования
                Button cancelButton = new Button(
                        "Отмена",
                        cancelEvent -> dialog.close()
                );

                dialog.getFooter().add(cancelButton, saveButton);
                dialog.open();
            });

            // Создаёт кнопку удаления поездки
            Button deleteButton = new Button("Удалить");
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);

            deleteButton.addClickListener(event -> {

                // Создаёт окно подтверждения удаления
                ConfirmDialog dialog = new ConfirmDialog();

                dialog.setHeader("Удаление поездки");

                dialog.setText(
                        "Вы действительно хотите удалить поездку №"
                                + trip.get("ID") + "?"
                );

                dialog.setCancelable(true);
                dialog.setCancelText("Отмена");

                dialog.setConfirmText("Удалить");
                dialog.setConfirmButtonTheme("error primary");

                dialog.addConfirmListener(confirmEvent -> {

                    Long id =
                            ((Number) trip.get("ID")).longValue();

                    try {
                        // Удаляет поездку из базы данных
                        repository.delete(id);

                        // Обновляет таблицу после удаления
                        grid.setItems(repository.findAll());

                        Notification.show("Поездка успешно удалена");

                    } catch (DataIntegrityViolationException e) {
                        Notification.show(
                                "Не удалось удалить поездку"
                        );
                    }
                });

                dialog.open();
            });

            // Объединяет обе кнопки в одном столбце
            HorizontalLayout actions =
                    new HorizontalLayout(editButton, deleteButton);

            return actions;

        }).setHeader("Действия");

        grid.setItems(repository.findAll());
        grid.setWidthFull();

        // Создаёт список автомобилей для выбора
        ComboBox<Map<String, Object>> carField =
                new ComboBox<>("Автомобиль");

        List<Map<String, Object>> cars = carRepository.findAll();

        carField.setItems(cars);
        carField.setItemLabelGenerator(car ->
                car.get("BRAND") + " " +
                        car.get("MODEL") + " (" +
                        car.get("LICENSE_PLATE") + ")"
        );

        // Создаёт список водителей для выбора
        ComboBox<Map<String, Object>> driverField =
                new ComboBox<>("Водитель");

        List<Map<String, Object>> drivers =
                driversRepository.findAll();

        driverField.setItems(drivers);
        driverField.setItemLabelGenerator(driver ->
                driver.get("FULL_NAME").toString()
        );

        // Создаёт поля даты и расстояния
        DatePicker dateField = new DatePicker("Дата поездки");
        dateField.setValue(LocalDate.now());

        IntegerField distanceField =
                new IntegerField("Расстояние, км");

        distanceField.setMin(1);

        // Создаёт кнопку добавления поездки
        Button addButton = new Button("Добавить", event -> {

            Map<String, Object> selectedCar =
                    carField.getValue();

            Map<String, Object> selectedDriver =
                    driverField.getValue();

            LocalDate date = dateField.getValue();
            Integer distance = distanceField.getValue();

            // Проверяет заполнение обязательных полей
            if (selectedCar == null ||
                    selectedDriver == null ||
                    date == null ||
                    distance == null) {

                Notification.show("Заполните все поля");
                return;
            }

            // Проверяет корректность расстояния
            if (distance <= 0) {
                Notification.show(
                        "Расстояние должно быть больше нуля"
                );
                return;
            }

            // Получает идентификаторы выбранных записей
            Long carId =
                    ((Number) selectedCar.get("ID")).longValue();

            Long driverId =
                    ((Number) selectedDriver.get("ID")).longValue();

            // Сохраняет новую поездку в базе данных
            repository.add(carId, driverId, date, distance);

            // Обновляет таблицу после добавления
            grid.setItems(repository.findAll());

            // Очищает поля формы
            carField.clear();
            driverField.clear();
            dateField.setValue(LocalDate.now());
            distanceField.clear();

            Notification.show("Поездка успешно добавлена");
        });

        // Объединяет поля и кнопку в одну строку
        HorizontalLayout form = new HorizontalLayout(
                carField,
                driverField,
                dateField,
                distanceField,
                addButton
        );

        form.setAlignItems(Alignment.END);
        form.setWidthFull();
        form.getStyle().set("flex-wrap", "wrap");

        // Добавляет форму и таблицу на страницу
        add(title, form, grid);

    }
}
