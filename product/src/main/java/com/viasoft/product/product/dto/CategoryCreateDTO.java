package com.viasoft.product.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Payload para criar categoria */
public record CategoryCreateDTO(
        @NotBlank @Size(max = 80) String name
) {}
