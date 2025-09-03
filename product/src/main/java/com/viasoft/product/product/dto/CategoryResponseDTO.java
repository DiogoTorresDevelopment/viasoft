package com.viasoft.product.product.dto;

import java.time.Instant;

/** Resposta padrão da categoria */
public record CategoryResponseDTO(
        Long id,
        String name,
        Instant createdAt,
        Instant updatedAt
) {}
