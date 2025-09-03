package com.viasoft.product.shared.config;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ActuatorInfoConfig {

    @Bean
    public InfoContributor appInfo() {
        return (Info.Builder builder) -> builder
            .withDetail("app", 
                java.util.Map.of(
                    "name", "product-api",
                    "env", "local",
                    "owner", "diogo.torres"
                )
            ).build();
    }
}
