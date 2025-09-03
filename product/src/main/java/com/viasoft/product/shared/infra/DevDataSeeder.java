package com.viasoft.product.shared.infra;

import com.viasoft.product.product.domain.Category;
import com.viasoft.product.product.domain.Product;
import com.viasoft.product.product.repository.CategoryRepository;
import com.viasoft.product.product.repository.ProductRepository;
import java.math.BigDecimal;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Semeia dados de exemplo apenas no perfil 'dev'.
 * Executa após a aplicação subir e as migrações rodarem.
 */
@Component
@Profile(Profiles.DEV)
public class DevDataSeeder implements ApplicationRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DevDataSeeder(CategoryRepository categoryRepository,
                         ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (categoryRepository.count() == 0) {
            Category cafe = Category.builder().name("Café").build();
            Category acessorios = Category.builder().name("Acessórios").build();
            categoryRepository.save(cafe);
            categoryRepository.save(acessorios);

            if (!productRepository.existsBySku("SKU-001")) {
                productRepository.save(Product.builder()
                        .name("Café Premium 500g")
                        .sku("SKU-001")
                        .price(new BigDecimal("45.90"))
                        .stock(25)
                        .category(cafe)
                        .build());
            }
            if (!productRepository.existsBySku("SKU-002")) {
                productRepository.save(Product.builder()
                        .name("Coadores de Papel (100 un.)")
                        .sku("SKU-002")
                        .price(new BigDecimal("19.90"))
                        .stock(100)
                        .category(acessorios)
                        .build());
            }
        }
    }
}
