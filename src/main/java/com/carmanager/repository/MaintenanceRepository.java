
package com.carmanager.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
public class MaintenanceRepository {

    private final JdbcTemplate jdbcTemplate;

    public MaintenanceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> findAll() {

        String sql = """
               
                SELECT
                   m.ID,
                   m.CAR_ID,
                   b.NAME || ' ' || c.MODEL AS CAR,
                   c.LICENSE_PLATE,
                   m.SERVICE_DATE,
                   m.DESCRIPTION,
                   m.COST
               FROM MAINTENANCE m
               JOIN CARS c ON m.CAR_ID = c.ID
               JOIN CAR_BRANDS b ON c.BRAND_ID = b.ID
               ORDER BY m.ID
                """;

        return jdbcTemplate.queryForList(sql);
    }

    // Добавляет запись технического обслуживания в бд
    public void add(Long carId, LocalDate serviceDate,
                    String description, BigDecimal cost) {

        String sql = """
                INSERT INTO MAINTENANCE
                    (CAR_ID, SERVICE_DATE, DESCRIPTION, COST)
                VALUES (?, ?, ?, ?)
                """;

        jdbcTemplate.update(
                sql,
                carId,
                java.sql.Date.valueOf(serviceDate),
                description,
                cost
        );
    }

    // Обновляет существующую запись технического обслуживания
    public void update(Long id, Long carId, LocalDate serviceDate, String description, BigDecimal cost) {

        String sql = """
                UPDATE MAINTENANCE
                SET CAR_ID = ?,
                    SERVICE_DATE = ?,
                    DESCRIPTION = ?,
                    COST = ?
                WHERE ID = ?
                """;

        jdbcTemplate.update(sql, carId, java.sql.Date.valueOf(serviceDate), description, cost, id);
    }

    // Удаляет запись технического обслуживания по ее ID
    public void delete(Long id) {

        String sql = "DELETE FROM MAINTENANCE WHERE ID = ?";

        jdbcTemplate.update(sql, id);
    }
    // Возвращает общую стоимость техобслуживания для дашборда
    public BigDecimal getTotalCost() {

        String sql = "SELECT SUM(COST) FROM MAINTENANCE";

        BigDecimal total = jdbcTemplate.queryForObject(
                sql, BigDecimal.class
        );

        return total == null ? BigDecimal.ZERO : total;
    }
}
