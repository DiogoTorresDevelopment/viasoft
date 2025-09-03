package com.viasoft.product.util;

import com.viasoft.product.product.dto.ProductCreateDTO;

import java.math.BigDecimal;

public final class TestDataFactory {
    private TestDataFactory(){}

    public static ProductCreateDTO newProduct(String sku) {
        return new ProductCreateDTO("Item " + sku, sku, new BigDecimal("12.34"), 5, null);
    }
}
