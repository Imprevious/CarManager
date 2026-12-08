
package com.carmanager.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class CarRepository {

    private final JdbcTemplate jdbcTemplate;

    public CarRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> findAll() { // Получает список автомобилей из бд

        String sql = """
                SELECT
                    c.ID,
                    c.BRAND_ID,
                    b.NAME AS BRAND,
                    c.MODEL,
                    c.LICENSE_PLATE,
                    c.PRODUCTION_YEAR,
                    c.MILEAGE
                FROM CARS c
                JOIN CAR_BRANDS b ON c.BRAND_ID = b.ID
                ORDER BY c.ID
                """;

        return jdbcTemplate.queryForList(sql);
    }

    public void add(Long brandId, String model, // добавленение авто
                    String licensePlate, int year, int mileage) {

        String sql = """
            INSERT INTO CARS
                (BRAND_ID, MODEL, LICENSE_PLATE,
                 PRODUCTION_YEAR, MILEAGE)
            VALUES (?, ?, ?, ?, ?)
            """;

        jdbcTemplate.update(sql, brandId, model, licensePlate, year, mileage);
    }

    public void update(Long id, Long brandId, String model,
                       String licensePlate, int year, int mileage) {

        // Обновляет данные выбранного автомобиля
        String sql = """
            UPDATE CARS
            SET BRAND_ID = ?,
                MODEL = ?,
                LICENSE_PLATE = ?,
                PRODUCTION_YEAR = ?,
                MILEAGE = ?
            WHERE ID = ?
            """;

        jdbcTemplate.update(sql, brandId, model, licensePlate, year, mileage, id);
    }

    // Удаляет автомобиль из бд
    public void delete(Long id) {

        String sql = "DELETE FROM CARS WHERE ID = ?";

        jdbcTemplate.update(sql, id);
    }
    // Проверяет наличие номера у других автомобилей
    public boolean existsByLicensePlateExceptId(String licensePlate, Long id) {

        String sql = """
            SELECT COUNT(*)
            FROM CARS
            WHERE UPPER(TRIM(LICENSE_PLATE)) = UPPER(TRIM(?))
              AND ID <> ?
            """;

        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class, licensePlate, id
        );

        return count != null && count > 0;
    }
    // Возвращает общее количество автомобилей для дашборда
    public int countCars() {

        String sql = "SELECT COUNT(*) FROM CARS";

        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class
        );

        return count == null ? 0 : count;
    }

     //Получает количество автомобилей каждой марки
    public List<Map<String, Object>> countCarsByBrand() {

        String sql = """
            SELECT b.NAME AS BRAND,
                   COUNT(c.ID) AS CAR_COUNT
            FROM CAR_BRANDS b
            LEFT JOIN CARS c ON c.BRAND_ID = b.ID
            GROUP BY b.ID, b.NAME
            ORDER BY CAR_COUNT DESC
            """;

        return jdbcTemplate.queryForList(sql);
    }

}
