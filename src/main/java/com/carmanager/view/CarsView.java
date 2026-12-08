
package com.carmanager.view;

import com.carmanager.repository.CarBrandRepository;
import com.carmanager.repository.CarRepository;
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
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Map;

@Route(value = "cars", layout = MainLayout.class)
@PageTitle("Автомобили | CarManager")
public class CarsView extends VerticalLayout {

    public CarsView(CarRepository repository, CarBrandRepository brandRepository) {

        H2 title = new H2("Автомобили");
        title.addClassName("main-title");
        // Таблица автомобилей
        Grid<Map<String, Object>> grid = new Grid<>();

        grid.addColumn(car -> car.get("ID"))
                .setHeader("ID");

        grid.addColumn(car -> car.get("BRAND"))
                .setHeader("Марка");

        grid.addColumn(car -> car.get("MODEL"))
                .setHeader("Модель");

        grid.addColumn(car -> car.get("LICENSE_PLATE"))
                .setHeader("Госномер");

        grid.addColumn(car -> car.get("PRODUCTION_YEAR"))
                .setHeader("Год выпуска");

        grid.addColumn(car -> car.get("MILEAGE"))
                .setHeader("Пробег, км");


        grid.setItems(repository.findAll());
        grid.setWidthFull();

        // Создает поле поиска автомобилей
        TextField searchField = new TextField();
        searchField.setPlaceholder("Модель или госномер");
        searchField.setClearButtonVisible(true);
        searchField.setVisible(false);

        // Создает кнопку поиска
        Button searchButton = new Button("Поиск");

        // Фильтрует автомобили при вводе текста
        searchField.addValueChangeListener(event -> {

            // Получает поисковый запрос
            String search = event.getValue().trim().toLowerCase();

            // Получает список автомобилей из базы данных
            List<Map<String, Object>> cars = repository.findAll();

            // Создает список найденных автомобилей
            List<Map<String, Object>> filteredCars = new java.util.ArrayList<>();

            for (Map<String, Object> car : cars) {

                // Получает модель и госномер автомобиля
                String model = car.get("MODEL").toString().toLowerCase();
                String plate = car.get("LICENSE_PLATE").toString().toLowerCase();

                // Проверяет совпадение с поисковым запросом
                if (model.contains(search) || plate.contains(search)) {
                    filteredCars.add(car);
                }
            }

            // Обновляет таблицу найденными автомобилями
            grid.setItems(filteredCars);
        });

        // Показывает или скрывает поле поиска
        searchButton.addClickListener(event -> {
            boolean visible = !searchField.isVisible();
            searchField.setVisible(visible);

            if (!visible) {
                searchField.clear();
            }
        });

        // Выпадающий список марок
        ComboBox<Map<String, Object>> brandField =
                new ComboBox<>("Марка");

        List<Map<String, Object>> brands =
                brandRepository.findAll();

        brandField.setItems(brands);

        brandField.setItemLabelGenerator(
                brand -> brand.get("NAME").toString()
        );

        // Поля автомобиля
        TextField modelField = new TextField("Модель");
        TextField plateField = new TextField("Госномер");
        IntegerField yearField = new IntegerField("Год выпуска");
        IntegerField mileageField = new IntegerField("Пробег, км");

        // Добавляет столбец с кнопкой редактирования автомобиля
        grid.addComponentColumn(car -> {

            Button editButton = new Button("Изменить");

            editButton.addClickListener(event -> {

                // Создаёт диалоговое окно редактирования
                Dialog dialog = new Dialog();
                dialog.setHeaderTitle("Редактирование автомобиля");

                // Получает список марок из базы данных
                ComboBox<Map<String, Object>> editBrand = new ComboBox<>("Марка");

                editBrand.setItems(brands);
                editBrand.setItemLabelGenerator(
                        brand -> brand.get("NAME").toString()
                );

                // Устанавливает текущую марку автомобиля
                Long currentBrandId =
                        ((Number) car.get("BRAND_ID")).longValue();

                // Ищет текущую марку автомобиля
                for (Map<String, Object> brand : brands) { // перебор всех марок

                    Long brandId = ((Number) brand.get("ID")).longValue(); // получает айди марки

                    if (brandId.equals(currentBrandId)) { // сравнивает

                        // Устанавливает найденную марку в ComboBox
                        editBrand.setValue(brand);
                        break;
                    }
                }

                // Заполняет поля текущими значениями
                TextField editModel = new TextField("Модель");
                editModel.setValue(car.get("MODEL").toString());

                TextField editPlate = new TextField("Госномер");
                editPlate.setValue(car.get("LICENSE_PLATE").toString());

                IntegerField editYear = new IntegerField("Год выпуска");
                editYear.setMin(1800);
                editYear.setMax(java.time.Year.now().getValue() + 1);
                editYear.setValue(((Number) car.get("PRODUCTION_YEAR")).intValue());

                IntegerField editMileage = new IntegerField("Пробег, км");
                editMileage.setMin(0);
                editMileage.setValue(((Number) car.get("MILEAGE")).intValue());

                // Размещает поля в диалоговом окне
                dialog.add(new VerticalLayout(editBrand, editModel, editPlate, editYear, editMileage));

                // Сохраняет изменения в бд
                Button saveButton = new Button("Сохранить", saveEvent -> {

                    Map<String, Object> selectedBrand = editBrand.getValue();

                    String model = editModel.getValue().trim();
                    String plate = editPlate.getValue().trim();
                    Integer year = editYear.getValue();
                    Integer mileage = editMileage.getValue();

                    if (selectedBrand == null || model.isEmpty() || plate.isEmpty() ||
                            year == null || mileage == null) {
                        Notification.show("Заполните все поля");
                        return;
                    }

                    if (year < 1886 || year > java.time.Year.now().getValue() + 1 || mileage < 0) {
                        Notification.show("Проверьте год и пробег");
                        return;
                    }

                    Long id = ((Number) car.get("ID")).longValue();
                    Long brandId = ((Number) selectedBrand.get("ID")).longValue();

                    // Проверяет уникальность госномера при редактировании
                    if (repository.existsByLicensePlateExceptId(plate, id)) {
                        Notification.show("Автомобиль с таким госномером уже существует");
                        return;
                    }

                    try {
                        repository.update(
                                id, brandId, model, plate, year, mileage
                        );

                        // Обновляет данные таблицы
                        grid.setItems(repository.findAll());

                        dialog.close();
                        Notification.show("Автомобиль успешно обновлён");

                    } catch (DataIntegrityViolationException e) {
                        Notification.show(
                                "Ошибка: госномер уже используется"
                        );
                    }
                });

                saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

                // Закрывает окно без сохранения
                Button cancelButton = new Button("Отмена", cancelEvent -> dialog.close()
                );

                dialog.getFooter().add(cancelButton, saveButton);
                dialog.open();
            });


            // Создаёт кнопку удаления автомобиля
            Button deleteButton = new Button("Удалить");
            deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);

            deleteButton.addClickListener(event -> {

                // Создаёт окно подтверждения удаления
                ConfirmDialog dialog = new ConfirmDialog();

                dialog.setHeader("Удаление автомобиля");

                dialog.setText(
                        "Вы действительно хотите удалить автомобиль "
                                + car.get("BRAND") + " "
                                + car.get("MODEL") + "?"
                );

                dialog.setCancelable(true);
                dialog.setCancelText("Отмена");

                dialog.setConfirmText("Удалить");
                dialog.setConfirmButtonTheme("error primary");

                dialog.addConfirmListener(confirmEvent -> {

                    Long id = ((Number) car.get("ID")).longValue();

                    try {
                        // Удаляет автомобиль из базы данных
                        repository.delete(id);

                        // Обновляет данные таблицы
                        grid.setItems(repository.findAll());

                        Notification.show("Автомобиль успешно удалён");

                    } catch (DataIntegrityViolationException e) {
                        Notification.show(
                                "Нельзя удалить автомобиль: "
                                        + "с ним связаны поездки "
                                        + "или техническое обслуживание"
                        );
                    }
                });

                dialog.open();
            });

            // Объединяет кнопки редактирования и удаления
            HorizontalLayout actions = new HorizontalLayout(editButton, deleteButton);
            return actions;

        }).setHeader("Действия");



        yearField.setMin(1886);
        yearField.setMax(java.time.Year.now().getValue() + 1);
        mileageField.setMin(0);

        // Кнопка добавления
        Button addButton = new Button("Добавить", event -> {

            Map<String, Object> selectedBrand = brandField.getValue();

            String model = modelField.getValue().trim();
            String plate = plateField.getValue().trim();
            Integer year = yearField.getValue();
            Integer mileage = mileageField.getValue();

            if (selectedBrand == null || model.isEmpty() || plate.isEmpty() ||
                    year == null || mileage == null) {

                Notification.show("Заполните все поля");
                return;
            }

            if (year < 1886 || year > java.time.Year.now().getValue() + 1 || mileage < 0) {
                Notification.show("Проверьте год выпуска и пробег");
                return;
            }

            Long brandId = ((Number) selectedBrand.get("ID")).longValue(); //получает ID выбранной марки автомобиля и преобразует его в тип Long чтобы в оракл отправить

            try {
                repository.add(brandId, model, plate, year, mileage
                );

                // Обновляет таблицу
                grid.setItems(repository.findAll());

                // Очищает поля
                brandField.clear();
                modelField.clear();
                plateField.clear();
                yearField.clear();
                mileageField.clear();

                Notification.show(
                        "Автомобиль успешно добавлен"
                );

            } catch (DataIntegrityViolationException e) {

                Notification.show(
                        "Ошибка: проверьте госномер и данные автомобиля"
                );
            }
        });

        // Форма после объявления всех полей
        HorizontalLayout form = new HorizontalLayout(brandField, modelField, plateField, yearField, mileageField, addButton
        );

        form.setAlignItems(Alignment.END);
        form.setWidthFull();
        form.getStyle().set("flex-wrap", "wrap");

        // Размещает кнопку поиска и поле ввода
        HorizontalLayout searchLayout = new HorizontalLayout(
                searchButton,
                searchField
        );

        searchLayout.setAlignItems(Alignment.CENTER);

        // Добавляет компоненты на страницу
        add(title, form, searchLayout, grid);

    }
}
