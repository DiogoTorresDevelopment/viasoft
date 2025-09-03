package com.viasoft.product.product.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Payload para criar produto */
public record ProductCreateDTO(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 50)  String sku,
        @NotNull  @Positive        BigDecimal price,
        @NotNull  @Min(0)          Integer stock,
        Long                         categoryId
) {}
