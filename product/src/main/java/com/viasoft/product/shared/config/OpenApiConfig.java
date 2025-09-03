package com.viasoft.product.shared.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Product API",
        version = "v1",
        description = "CRUD de produtos e categorias com filtros e paginação.",
        contact = @Contact(name = "Diogo Torres")
    ),
    servers = {
        @Server(url = "http://localhost:8080", description = "Local")
    }
)
public class OpenApiConfig {

    @Bean
    public GroupedOpenApi productGroup() {
        return GroupedOpenApi.builder()
            .group("product")
            .packagesToScan("com.viasoft.product")
            .pathsToMatch("/api/**")
            .build();
    }
}
