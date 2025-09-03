package com.viasoft.product.product.repository;


import java.math.BigDecimal;


public interface ProductListView {
    Long getId();
    String getName();
    String getSku();
    BigDecimal getPrice();
    Integer getStock();

   
    String getCategoryName();
}
    