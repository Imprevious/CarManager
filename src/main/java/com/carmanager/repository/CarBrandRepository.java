
package com.carmanager.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class CarBrandRepository {

    private final JdbcTemplate jdbcTemplate; // выполняет SQL-запросы через JDBC

    public CarBrandRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    public void add(String name, String country) { // добавление

        String sql = """
            INSERT INTO CAR_BRANDS (NAME, COUNTRY)
            VALUES (?, ?)
            """;

        jdbcTemplate.update(sql, name, country);
    }


    public void delete(Long id) { // удаление

        String sql = "DELETE FROM CAR_BRANDS WHERE ID = ?";

        jdbcTemplate.update(sql, id);
    }

    // Получает список автомобилей из бд
    public List<Map<String, Object>> findAll() {

        String sql = """
            SELECT ID, NAME, COUNTRY
            FROM CAR_BRANDS
            ORDER BY ID
            """;

        return jdbcTemplate.queryForList(sql);
    }
    // Изменение
    public void update(Long id, String name, String country) {

        String sql = """
            UPDATE CAR_BRANDS
            SET NAME = ?, COUNTRY = ?
            WHERE ID = ?
            """;

        jdbcTemplate.update(sql, name, country, id);
    }
}
