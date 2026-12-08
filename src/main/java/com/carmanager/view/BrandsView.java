
package com.carmanager.view;

import com.carmanager.repository.CarBrandRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Route(value = "brands", layout = MainLayout.class)
@PageTitle("Марки | CarManager")
public class BrandsView extends VerticalLayout {

    public BrandsView(CarBrandRepository repository) {

        H2 title = new H2("Марки автомобилей");
            title.addClassName("main-title");

        Grid<Map<String, Object>> grid = new Grid<>();

        // Создает фильтр по стране производителя
        ComboBox<String> countryFilter =
                new ComboBox<>("Страна производителя");

        countryFilter.setPlaceholder("Все страны");
        countryFilter.setClearButtonVisible(true);

        // Получает страны из бд
        List<Map<String, Object>> brands = repository.findAll();
        List<String> countries = new ArrayList<>();

        for (Map<String, Object> brand : brands) {
            String country = brand.get("COUNTRY").toString();

            if (!countries.contains(country)) {
                countries.add(country);
            }
        }

        countryFilter.setItems(countries);

        // Обновляет таблицу с учетом выбранной страны
        Runnable updateTable = () -> {

            String selectedCountry = countryFilter.getValue();

            List<Map<String, Object>> filteredBrands = new ArrayList<>();

            for (Map<String, Object> brand : repository.findAll()) {

                String country = brand.get("COUNTRY").toString();

                if (selectedCountry == null ||
                        country.equals(selectedCountry)) {
                    filteredBrands.add(brand);
                }
            }

            grid.setItems(filteredBrands);
        };

        // Применяет фильтр при изменении страны
        countryFilter.addValueChangeListener(event -> updateTable.run());

        grid.addColumn(brand -> brand.get("ID"))
                .setHeader("ID");

        grid.addColumn(brand -> brand.get("NAME"))
                .setHeader("Марка");

        grid.addColumn(brand -> brand.get("COUNTRY"))
                .setHeader("Страна");

        grid.addComponentColumn(brand -> {

            Button deleteButton = new Button("Удалить"); // кнопка удалить
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);

            deleteButton.addClickListener(event -> {

                ConfirmDialog dialog = new ConfirmDialog();

                dialog.setHeader("Удаление марки");
                dialog.setText(
                        "Вы действительно хотите удалить марку "
                                + brand.get("NAME") + "?"
                );

                dialog.setCancelable(true);
                dialog.setCancelText("Отмена");

                dialog.setConfirmText("Удалить");

                dialog.addConfirmListener(confirm -> {
                    try {
                        Long id = ((Number) brand.get("ID")).longValue();

                        repository.delete(id);

                        updateTable.run();

                        Notification.show("Марка удалена");

                    } catch (DataIntegrityViolationException e) {

                        Notification.show(
                                "Нельзя удалить марку: с ней связаны автомобили"
                        );
                    }
                });

                dialog.open();
            });

            Button editButton = new Button("Изменить");

            editButton.addClickListener(event -> {

                Dialog dialog = new Dialog();
                dialog.setHeaderTitle("Редактирование марки");

                TextField editName = new TextField("Название марки");
                TextField editCountry = new TextField("Страна");

                editName.setValue(brand.get("NAME").toString());
                editCountry.setValue(brand.get("COUNTRY").toString());

                VerticalLayout fields = new VerticalLayout(
                        editName, editCountry
                );

                dialog.add(fields);

                Button saveButton = new Button("Сохранить", saveEvent -> {

                    String name = editName.getValue().trim();
                    String country = editCountry.getValue().trim();

                    if (name.isEmpty() || country.isEmpty()) {
                        Notification.show("Заполните все поля");
                        return;
                    }

                    Long id = ((Number) brand.get("ID")).longValue();

                    repository.update(id, name, country);

                    updateTable.run();

                    dialog.close();

                    Notification.show("Марка успешно обновлена");
                });

                saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

                Button cancelButton = new Button(
                        "Отмена",
                        cancelEvent -> dialog.close()
                );

                dialog.getFooter().add(cancelButton, saveButton);

                dialog.open();
            });

            return new HorizontalLayout(editButton, deleteButton);

        }).setHeader("Действия");

        updateTable.run();
        grid.setWidthFull();

        TextField nameField = new TextField("Название марки");
        TextField countryField = new TextField("Страна");

        Button addButton = new Button("Добавить", event -> {

            String name = nameField.getValue().trim();
            String country = countryField.getValue().trim();

            if (name.isEmpty() || country.isEmpty()) {
                Notification.show("Заполните все поля");
                return;
            }

            repository.add(name, country);

            updateTable.run();

            nameField.clear();
            countryField.clear();

            Notification.show("Марка успешно добавлена");
        });

        HorizontalLayout form = new HorizontalLayout(
                nameField, countryField, addButton
        );

        form.setAlignItems(Alignment.END);

        add(title, form, countryFilter, grid);
    }
}
