package com.viasoft.product.shared.infra;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Verificação extra no /actuator/health: conexão e contagem básica.
 */
@Component
public class DatabaseHealthIndicator implements HealthIndicator {

    private final JdbcTemplate jdbc;

    public DatabaseHealthIndicator(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Health health() {
        try {
            Integer one = jdbc.queryForObject("SELECT 1", Integer.class);
            Integer products = safeCount("products");
            Integer categories = safeCount("categories");

            return Health.up()
                    .withDetail("select1", one)
                    .withDetail("tables.products.count", products)
                    .withDetail("tables.categories.count", categories)
                    .build();
        } catch (Exception e) {
            return Health.down(e).build();
        }
    }

    private Integer safeCount(String table) {
        try {
            return jdbc.queryForObject("SELECT COUNT(1) FROM " + table, Integer.class);
        } catch (Exception e) {
            // tabela pode não existir ainda (primeira migração)
            return -1;
        }
    }
}
