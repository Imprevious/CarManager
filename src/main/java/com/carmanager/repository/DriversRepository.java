
package com.carmanager.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class DriversRepository {

    private final JdbcTemplate jdbcTemplate;

    public DriversRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> findAll() {

        String sql = """
                SELECT
                    ID,
                    FULL_NAME,
                    LICENSE_NUMBER,
                    PHONE
                FROM DRIVERS
                ORDER BY ID
                """;

        return jdbcTemplate.queryForList(sql);
    }

    // Добавляет нового водителя в бд
    public void add(String fullName, String licenseNumber, String phone) {

        String sql = """
                INSERT INTO DRIVERS
                    (FULL_NAME, LICENSE_NUMBER, PHONE)
                VALUES (?, ?, ?)
                """;

        jdbcTemplate.update(sql, fullName, licenseNumber, phone);
    }

    // Обновляет данные водителя по его ID
    public void update(Long id, String fullName,
                       String licenseNumber, String phone) {

        String sql = """
                UPDATE DRIVERS
                SET FULL_NAME = ?,
                    LICENSE_NUMBER = ?,
                    PHONE = ?
                WHERE ID = ?
                """;

        jdbcTemplate.update(
                sql, fullName, licenseNumber, phone, id
        );
    }

    // Проверяет наличие номера удостоверения у других водителей
    public boolean existsByLicenseNumberExceptId(
            String licenseNumber, Long id) {

        String sql = """
                SELECT COUNT(*)
                FROM DRIVERS
                WHERE REPLACE(LICENSE_NUMBER, ' ', '') =
                      REPLACE(?, ' ', '')
                  AND ID <> ?
                """;

        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class, licenseNumber, id
        );

        return count != null && count > 0;
    }

    // Удаляет водителя из бд по его ID
    public void delete(Long id) {

        String sql = "DELETE FROM DRIVERS WHERE ID = ?";

        jdbcTemplate.update(sql, id);
    }
    // Возвращает общее количество водителей для дашборда
    public int countDrivers() {

        String sql = "SELECT COUNT(*) FROM DRIVERS";

        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class
        );

        return count == null ? 0 : count;
    }
}
