package com.viasoft.product.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Payload para atualizar categoria */
public record CategoryUpdateDTO(
        @NotBlank @Size(max = 80) String name
) {}
