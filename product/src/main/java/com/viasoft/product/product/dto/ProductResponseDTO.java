package com.viasoft.product.product.dto;

import java.math.BigDecimal;
import java.time.Instant;

/** Resposta padrão do produto */
public record ProductResponseDTO(
        Long id,
        String name,
        String sku,
        BigDecimal price,
        Integer stock,
        Long categoryId,
        String categoryName,
        Instant createdAt,
        Instant updatedAt
) {}
