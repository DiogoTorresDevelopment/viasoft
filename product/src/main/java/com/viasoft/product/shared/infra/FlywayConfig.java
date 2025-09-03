package com.viasoft.product.shared.infra;

import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlywayConfig {

    @Bean
    public FlywayConfigurationCustomizer flywayCustomizer() {
        return (FluentConfiguration cfg) -> {
            cfg.baselineOnMigrate(true);
            cfg.validateMigrationNaming(true);
            cfg.cleanDisabled(true);
        };
    }
}
