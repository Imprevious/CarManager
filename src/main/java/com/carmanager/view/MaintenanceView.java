
package com.carmanager.view;

import com.carmanager.repository.CarRepository;
import com.carmanager.repository.MaintenanceRepository;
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
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Route(value = "maintenance", layout = MainLayout.class)
@PageTitle("Техобслуживание | CarManager")
public class MaintenanceView extends VerticalLayout {

    public MaintenanceView(
            MaintenanceRepository repository,
            CarRepository carRepository) {

        H2 title = new H2("Техническое обслуживание");
        title.addClassName("main-title");

        // Создаёт таблицу технического обслуживания
        Grid<Map<String, Object>> grid = new Grid<>();

        grid.addColumn(item -> item.get("ID"))
                .setHeader("ID");

        grid.addColumn(item -> item.get("CAR"))
                .setHeader("Автомобиль");

        grid.addColumn(item -> item.get("LICENSE_PLATE"))
                .setHeader("Госномер");

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd.MM.yyyy");

        // Отображает дату обслуживания в привычном формате
        grid.addColumn(item -> {
            Object date = item.get("SERVICE_DATE");

            if (date == null) {
                return "";
            }

            if (date instanceof Timestamp timestamp) {
                return timestamp.toLocalDateTime().format(formatter);
            }

            if (date instanceof Date sqlDate) {
                return sqlDate.toLocalDate().format(formatter);
            }

            if (date instanceof LocalDateTime localDateTime) {
                return localDateTime.format(formatter);
            }

            if (date instanceof LocalDate localDate) {
                return localDate.format(formatter);
            }

            return date.toString();

        }).setHeader("Дата обслуживания");

        grid.addColumn(item -> item.get("DESCRIPTION"))
                .setHeader("Описание работ");

        grid.addColumn(item -> item.get("COST"))
                .setHeader("Стоимость, руб.");

        // Добавляет столбец с кнопками управления записями
        grid.addComponentColumn(item -> {

            Button editButton = new Button("Изменить");

            editButton.addClickListener(event -> {

                // Создаёт окно редактирования обслуживания
                Dialog dialog = new Dialog();
                dialog.setHeaderTitle("Редактирование обслуживания");

                // Получает список автомобилей из базы данных
                List<Map<String, Object>> cars =
                        carRepository.findAll();

                ComboBox<Map<String, Object>> editCar =
                        new ComboBox<>("Автомобиль");

                editCar.setItems(cars);
                editCar.setItemLabelGenerator(car ->
                        car.get("BRAND") + " " +
                                car.get("MODEL") + " (" +
                                car.get("LICENSE_PLATE") + ")"
                );

                // Устанавливает автомобиль текущей записи
                Long currentCarId = ((Number) item.get("CAR_ID")).longValue();

                // Ищет текущий автомобиль
                for (Map<String, Object> car : cars) {

                    Long carId = ((Number) car.get("ID")).longValue();

                    if (carId.equals(currentCarId)) {

                        // Устанавливает найденный автомобиль в ComboBox
                        editCar.setValue(car);
                        break;
                    }
                }

                // Устанавливает дату текущего обслуживания
                DatePicker editDate =
                        new DatePicker("Дата обслуживания");

                Object serviceDate = item.get("SERVICE_DATE");

                if (serviceDate instanceof Timestamp timestamp) {
                    editDate.setValue(
                            timestamp.toLocalDateTime().toLocalDate()
                    );
                } else if (serviceDate instanceof Date sqlDate) {
                    editDate.setValue(sqlDate.toLocalDate());
                } else if (serviceDate instanceof LocalDateTime dateTime) {
                    editDate.setValue(dateTime.toLocalDate());
                } else if (serviceDate instanceof LocalDate localDate) {
                    editDate.setValue(localDate);
                }

                // Заполняет описание текущими данными
                TextField editDescription = new TextField("Описание работ");

                editDescription.setMaxLength(255);
                editDescription.setValue(
                        item.get("DESCRIPTION").toString()
                );

                // Устанавливает текущую стоимость обслуживания
                BigDecimalField editCost =
                        new BigDecimalField("Стоимость, руб.");

                editCost.setValue(
                        new BigDecimal(item.get("COST").toString())
                );

                dialog.add(new VerticalLayout(editCar, editDate, editDescription, editCost
                ));

                // Создаёт кнопку сохранения изменений
                Button saveButton =
                        new Button("Сохранить", saveEvent -> {

                            Map<String, Object> selectedCar =
                                    editCar.getValue();

                            LocalDate date = editDate.getValue();
                            String description =
                                    editDescription.getValue().trim();

                            BigDecimal cost = editCost.getValue();

                            // Проверяет заполнение обязательных полей
                            if (selectedCar == null || date == null || description.isEmpty() || cost == null) {
                                Notification.show("Заполните все поля");
                                return;
                            }

                            // Проверяет допустимость стоимости
                            if (cost.compareTo(BigDecimal.ZERO) < 0 ||
                                    cost.scale() > 2 ||
                                    cost.compareTo(
                                            new BigDecimal("99999999.99")
                                    ) > 0) {

                                Notification.show(
                                        "Укажите корректную стоимость"
                                );
                                return;
                            }

                            Long id =
                                    ((Number) item.get("ID")).longValue();

                            Long carId =
                                    ((Number) selectedCar.get("ID")).longValue();

                            try {
                                // Сохраняет изменения в Oracle
                                repository.update(
                                        id, carId, date, description, cost
                                );

                                // Обновляет таблицу после сохранения
                                grid.setItems(repository.findAll());

                                dialog.close();
                                Notification.show("Обслуживание обновлено");

                            } catch (DataIntegrityViolationException e) {
                                Notification.show(
                                        "Не удалось обновить обслуживание"
                                );
                            }
                        });

                saveButton.addThemeVariants(
                        ButtonVariant.LUMO_PRIMARY
                );

                Button cancelButton = new Button(
                        "Отмена",
                        cancelEvent -> dialog.close()
                );

                dialog.getFooter().add(cancelButton, saveButton);
                dialog.open();
            });

            // Создаёт кнопку удаления записи обслуживания
            Button deleteButton = new Button("Удалить");
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);

            deleteButton.addClickListener(event -> {

                // Создаёт окно подтверждения удаления
                ConfirmDialog dialog = new ConfirmDialog();

                dialog.setHeader("Удаление обслуживания");

                dialog.setText(
                        "Вы действительно хотите удалить запись №"
                                + item.get("ID") + "?"
                );

                dialog.setCancelable(true);
                dialog.setCancelText("Отмена");

                dialog.setConfirmText("Удалить");
                dialog.setConfirmButtonTheme("error primary");

                dialog.addConfirmListener(confirmEvent -> {

                    Long id =
                            ((Number) item.get("ID")).longValue();

                    try {
                        // Удаляет запись из базы данных
                        repository.delete(id);

                        // Обновляет таблицу после удаления
                        grid.setItems(repository.findAll());

                        Notification.show(
                                "Обслуживание успешно удалено"
                        );

                    } catch (DataIntegrityViolationException e) {
                        Notification.show(
                                "Не удалось удалить обслуживание"
                        );
                    }
                });

                dialog.open();
            });

            // Объединяет кнопки в одном столбце
            HorizontalLayout actions =
                    new HorizontalLayout(editButton, deleteButton);

            return actions;

        }).setHeader("Действия");

        grid.setItems(repository.findAll());
        grid.setWidthFull();

        // Создаёт список автомобилей для добавления обслуживания
        ComboBox<Map<String, Object>> carField =
                new ComboBox<>("Автомобиль");

        carField.setItems(carRepository.findAll());

        carField.setItemLabelGenerator(car ->
                car.get("BRAND") + " " +
                        car.get("MODEL") + " (" +
                        car.get("LICENSE_PLATE") + ")"
        );

        // Создаёт поля для новой записи обслуживания
        DatePicker dateField =
                new DatePicker("Дата обслуживания");

        dateField.setValue(LocalDate.now());

        TextField descriptionField =
                new TextField("Описание работ");

        descriptionField.setMaxLength(255);

        BigDecimalField costField =
                new BigDecimalField("Стоимость, руб.");

        // Создаёт кнопку добавления обслуживания
        Button addButton = new Button("Добавить", event -> {

            Map<String, Object> selectedCar =
                    carField.getValue();

            LocalDate date = dateField.getValue();
            String description =
                    descriptionField.getValue().trim();

            BigDecimal cost = costField.getValue();

            // Проверяет заполнение обязательных полей
            if (selectedCar == null ||
                    date == null ||
                    description.isEmpty() ||
                    cost == null) {

                Notification.show("Заполните все поля");
                return;
            }

            // Проверяет допустимость стоимости
            if (cost.compareTo(BigDecimal.ZERO) < 0 ||
                    cost.scale() > 2 ||
                    cost.compareTo(
                            new BigDecimal("99999999.99")
                    ) > 0) {

                Notification.show(
                        "Укажите корректную стоимость"
                );
                return;
            }

            Long carId =
                    ((Number) selectedCar.get("ID")).longValue();

            try {
                // Добавляет запись обслуживания в Oracle
                repository.add(carId, date, description, cost);

                // Обновляет таблицу после добавления
                grid.setItems(repository.findAll());

                // Очищает поля формы
                carField.clear();
                dateField.setValue(LocalDate.now());
                descriptionField.clear();
                costField.clear();

                Notification.show(
                        "Обслуживание успешно добавлено"
                );

            } catch (DataIntegrityViolationException e) {
                Notification.show(
                        "Не удалось добавить обслуживание"
                );
            }
        });

        // Размещает поля и кнопку добавления в одной строке
        HorizontalLayout form = new HorizontalLayout(
                carField,
                dateField,
                descriptionField,
                costField,
                addButton
        );

        form.setAlignItems(Alignment.END);
        form.setWidthFull();
        form.getStyle().set("flex-wrap", "wrap");

        // Добавляет компоненты на страницу
        add(title, form, grid);
    }
}
