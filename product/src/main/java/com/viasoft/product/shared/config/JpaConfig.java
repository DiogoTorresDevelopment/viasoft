package com.viasoft.product.shared.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Liga auditoria JPA (@CreatedDate/@LastModifiedDate) usada nas entidades. */
@Configuration
@EnableJpaAuditing
public class JpaConfig {}
