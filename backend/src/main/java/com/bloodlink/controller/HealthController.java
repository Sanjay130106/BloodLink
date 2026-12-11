
package com.bloodlink.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getHealth() {

        Map<String, Object> response = new LinkedHashMap<>();
        Map<String, Object> database = new LinkedHashMap<>();

        response.put("service", "BloodLink API");
        response.put("timestamp", Instant.now().toString());

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT 1")) {

            if (resultSet.next()) {
                database.put("status", "UP");
                response.put("status", "UP");
                response.put("database", database);

                return ResponseEntity.ok(response);
            }

            throw new java.sql.SQLException("Database health check failed");

        } catch (Exception ex) {

            database.put("status", "DOWN");
            response.put("status", "DOWN");
            response.put("database", database);

            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(response);
        }
    }
}
