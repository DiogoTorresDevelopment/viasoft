package com.viasoft.product.product.dto;

import java.math.BigDecimal;

/** Filtros opcionais para listagem/paginação */
public record ProductFilter(
        String q,              
        Long categoryId,
        BigDecimal minPrice,
        BigDecimal maxPrice
) {}
