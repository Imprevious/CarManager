
package com.carmanager.view;

import com.carmanager.repository.DriversRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Route(value = "drivers", layout = MainLayout.class)
@PageTitle("Водители | CarManager")
public class DriversView extends VerticalLayout {

    public DriversView(DriversRepository repository) {

        H2 title = new H2("Водители");
        title.addClassName("main-title");

        Grid<Map<String, Object>> grid = new Grid<>();

        // Создаёт поле поиска по номеру удостоверения
        TextField searchField = new TextField();
        searchField.setPlaceholder("Номер удостоверения...");
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.setVisible(false);

        // Обновляет таблицу с учётом поискового запроса
        Runnable updateTable = () -> {

            String search = searchField.getValue().trim();

            // Получает всех водителей из базы данных
            List<Map<String, Object>> drivers = repository.findAll();
 
            // Список найденных водителей
            List<Map<String, Object>> filteredDrivers = new ArrayList<>();

            for (Map<String, Object> driver : drivers) {

                // Получает номер водительского удостоверения
                String licenseNumber =
                        driver.get("LICENSE_NUMBER").toString();

                // Проверяет совпадение с поисковым запросом
                if (licenseNumber.contains(search)) {
                    filteredDrivers.add(driver);
                }
            }

            // Обновляет таблицу
            grid.setItems(filteredDrivers);
        };

        // Выполняет поиск при вводе номера удостоверения
        searchField.addValueChangeListener(event -> updateTable.run());

        // Создаёт кнопку поиска
        Button searchButton = new Button("Поиск");

        // Показывает или скрывает поле поиска
        searchButton.addClickListener(event -> {

            boolean visible = !searchField.isVisible();
            searchField.setVisible(visible);

            if (!visible) {
                searchField.clear();
                updateTable.run();
            }
        });

        grid.addColumn(driver -> driver.get("ID"))
                .setHeader("ID");

        grid.addColumn(driver -> driver.get("FULL_NAME"))
                .setHeader("ФИО");

        grid.addColumn(driver -> driver.get("LICENSE_NUMBER"))
                .setHeader("Номер водительского удостоверения");

        grid.addColumn(driver -> driver.get("PHONE"))
                .setHeader("Телефон");


        // Добавляет столбец с действиями над водителями
        grid.addComponentColumn(driver -> {

            Button editButton = new Button("Изменить");

            editButton.addClickListener(event -> {

                // Создаёт окно редактирования водителя
                Dialog dialog = new Dialog();
                dialog.setHeaderTitle("Редактирование водителя");

                // Заполняет поля текущими данными водителя
                TextField editName = new TextField("ФИО");
                editName.setValue(driver.get("FULL_NAME").toString()
                );

                TextField editLicense = new TextField("Номер водительского удостоверения");

                editLicense.setMaxLength(11);
                editLicense.setValue(driver.get("LICENSE_NUMBER").toString()
                );

                TextField editPhone = new TextField("Телефон");

                Object phone = driver.get("PHONE");

                // телефон не обязателен
                if (phone == null) {
                    editPhone.setValue("");
                } else {
                    editPhone.setValue(phone.toString());
                }

                // Размещает поля в диалоговом окне
                dialog.add(new VerticalLayout(editName, editLicense, editPhone
                ));

                // Сохраняет изменения в базе данных
                Button saveButton = new Button("Сохранить", saveEvent -> {

                    String fullName = editName.getValue().trim();
                    String licenseNumber = editLicense.getValue().trim();
                    String phoneNumber = editPhone.getValue().trim();

                    // Проверяет обязательные поля
                    if (fullName.isEmpty() || licenseNumber.isEmpty()) {
                        Notification.show(
                                "Заполните ФИО и номер удостоверения"
                        );
                        return;
                    }

                    // Проверяет формат водительского удостоверения
                    if (!licenseNumber.matches("\\d{4}\\s?\\d{6}")) {
                        Notification.show(
                                "Номер удостоверения должен содержать 10 цифр"
                        );
                        return;
                    }

                    Long id = ((Number) driver.get("ID")).longValue(); // получает айди водителя редактируемого

                    // Проверяет уникальность номера водительского удостоверения
                    if (repository.existsByLicenseNumberExceptId(licenseNumber, id)) {
                        Notification.show("Водитель с таким номером удостоверения уже существует");
                        return;
                    }
                    try {
                        repository.update(id, fullName, licenseNumber, phoneNumber);

                        // Обновляет таблицу после сохранения
                        updateTable.run();

                        dialog.close();
                        Notification.show("Данные водителя обновлены");

                    } catch (DataIntegrityViolationException e) {
                        Notification.show("Ошибка: номер удостоверения уже используется");
                    }
                });

                saveButton.addThemeVariants(
                        ButtonVariant.LUMO_PRIMARY
                );

                // Закрывает окно без сохранения изменений
                Button cancelButton = new Button("Отмена", cancelEvent -> dialog.close()
                );

                dialog.getFooter().add(cancelButton, saveButton);
                dialog.open();
            });

            // Создаёт кнопку удаления водителя
            Button deleteButton = new Button("Удалить");
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);

            deleteButton.addClickListener(event -> {

                // Создаёт диалог подтверждения удаления
                ConfirmDialog dialog = new ConfirmDialog();

                dialog.setHeader("Удаление водителя");

                dialog.setText(
                        "Вы действительно хотите удалить водителя "
                                + driver.get("FULL_NAME") + "?"
                );

                dialog.setCancelable(true);
                dialog.setCancelText("Отмена");

                dialog.setConfirmText("Удалить");
                dialog.setConfirmButtonTheme("error primary");

                dialog.addConfirmListener(confirmEvent -> {

                    // Получает ID выбранного водителя
                    Long id = ((Number) driver.get("ID")).longValue();

                    try {
                        // Удаляет водителя из базы данных
                        repository.delete(id);

                        // Обновляет таблицу водителей
                        updateTable.run();

                        Notification.show("Водитель успешно удалён");

                    } catch (DataIntegrityViolationException e) {

                        Notification.show(
                                "Нельзя удалить водителя: "
                                        + "с ним связаны поездки"
                        );
                    }
                });

                dialog.open();
            });

            // Размещает обе кнопки в одном столбце
            HorizontalLayout actions = new HorizontalLayout(editButton, deleteButton);
            return actions;

        }).setHeader("Действия");


        updateTable.run();
        grid.setWidthFull();

        // Создаёт поля для ввода данных водителя
        TextField nameField = new TextField("ФИО");
        TextField licenseField = new TextField("Номер водительского удостоверения");
        licenseField.setMaxLength(11);
        TextField phoneField = new TextField("Телефон");

        nameField.setWidth("280px");
        licenseField.setWidth("280px");

        // Создаёт кнопку добавления водителя
        Button addButton = new Button("Добавить", event -> {


            // Получает значения из полей ввода
            String fullName = nameField.getValue().trim();
            String licenseNumber = licenseField.getValue().trim();
            String phone = phoneField.getValue().trim();

            // Проверяет заполнение обязательных полей
            if (fullName.isEmpty() || licenseNumber.isEmpty()) {
                Notification.show("Заполните ФИО и номер удостоверения");
                return;
            }

                // Проверяет формат удостоверения
                if (!licenseNumber.matches("\\d{4}\\s?\\d{6}")) {
                    Notification.show(
                            "Номер удостоверения должен содержать 10 цифр"
                    );
                    return;
                }


            try {
                // Сохраняет нового водителя в базе данных
                repository.add(fullName, licenseNumber, phone);

                // Обновляет таблицу после добавления
                updateTable.run();

                // Очищает поля ввода
                nameField.clear();
                licenseField.clear();
                phoneField.clear();

                Notification.show("Водитель успешно добавлен");

            } catch (DataIntegrityViolationException e) {
                Notification.show(
                        "Ошибка: водитель с таким номером удостоверения уже существует"
                );
            }
        });

        // Объединяет поля ввода и кнопку в одну строку
        HorizontalLayout form = new HorizontalLayout(
                nameField,
                licenseField,
                phoneField,
                addButton
        );

        form.setAlignItems(Alignment.END);
        form.setWidthFull();
        form.getStyle().set("flex-wrap", "wrap");


        // Размещает кнопку и поле поиска
        HorizontalLayout searchLayout = new HorizontalLayout(
                searchButton,
                searchField
        );

        searchLayout.setAlignItems(Alignment.CENTER);
        searchLayout.getStyle().set("flex-wrap", "wrap");

        // Добавляет компоненты на страницу
        add(title, form, searchLayout, grid);


    }
}
