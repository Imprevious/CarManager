
package com.carmanager.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
public class TripRepository {

    private final JdbcTemplate jdbcTemplate;

    public TripRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> findAll() {

        String sql = """
                SELECT
                t.ID,
                t.CAR_ID,
                t.DRIVER_ID,
                b.NAME || ' ' || c.MODEL AS CAR,
                c.LICENSE_PLATE,
                d.FULL_NAME AS DRIVER,
                t.TRIP_DATE,
                t.DISTANCE
                FROM TRIPS t
                JOIN CARS c ON t.CAR_ID = c.ID
                JOIN CAR_BRANDS b ON c.BRAND_ID = b.ID
                JOIN DRIVERS d ON t.DRIVER_ID = d.ID
                ORDER BY t.ID
                """;

        return jdbcTemplate.queryForList(sql);
    }

    // Добавляет новую поездку в бд
    public void add(Long carId, Long driverId, LocalDate tripDate, int distance) {

        String sql = """
                INSERT INTO TRIPS
                    (CAR_ID, DRIVER_ID, TRIP_DATE, DISTANCE)
                VALUES (?, ?, ?, ?)
                """;

        jdbcTemplate.update(sql, carId, driverId, java.sql.Date.valueOf(tripDate), distance);
    }

    // Обновляет данные существующей поездки
    public void update(Long id, Long carId, Long driverId, LocalDate tripDate, int distance) {

        String sql = """
                UPDATE TRIPS
                SET CAR_ID = ?,
                    DRIVER_ID = ?,
                    TRIP_DATE = ?,
                    DISTANCE = ?
                WHERE ID = ?
                """;

        jdbcTemplate.update(sql, carId, driverId, java.sql.Date.valueOf(tripDate), distance, id);// java.sql.Date.valueOf(tripDate) преобразует дату из джава в sql

    }

    // Удаляет поездку из бд по ее ID
    public void delete(Long id) {

        String sql = "DELETE FROM TRIPS WHERE ID = ?";

        jdbcTemplate.update(sql, id);
    }

    // Возвращает общее количество поездок для дашборда
    public int countTrips() {

        String sql = "SELECT COUNT(*) FROM TRIPS";

        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class
        );

        return count == null ? 0 : count;
    }

//     //Получает суммарное расстояние поездок каждого автомобиля.
//    public List<Map<String, Object>> getDistanceByCar() {
//
//        String sql = """
//            SELECT c.ID AS CAR_ID,
//                   b.NAME || ' ' || c.MODEL AS CAR,
//                   SUM(t.DISTANCE) AS TOTAL_DISTANCE
//            FROM TRIPS t
//            JOIN CARS c ON t.CAR_ID = c.ID
//            JOIN CAR_BRANDS b ON c.BRAND_ID = b.ID
//            GROUP BY c.ID, b.NAME, c.MODEL
//            ORDER BY TOTAL_DISTANCE DESC
//            """;
//
//        return jdbcTemplate.queryForList(sql);
//    }

}
