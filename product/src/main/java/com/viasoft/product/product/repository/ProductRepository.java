package com.viasoft.product.product.repository;

import com.viasoft.product.product.domain.Product;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository
        extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    boolean existsBySku(String sku);

    Optional<Product> findBySku(String sku);

    /** Exemplo de listagem usando projeção leve para render rápido em tabelas */
    @EntityGraph(attributePaths = {"category"}) // evita N+1 ao acessar category.name
    Page<ProductListView> findAllBy(Pageable pageable);
}
