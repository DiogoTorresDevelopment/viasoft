package com.viasoft.product.product.service;

import com.viasoft.product.product.domain.Category;
import com.viasoft.product.product.domain.Product;
import com.viasoft.product.product.dto.ProductCreateDTO;
import com.viasoft.product.product.dto.ProductUpdateDTO;
import com.viasoft.product.product.mapper.ProductMapper;
import com.viasoft.product.product.repository.CategoryRepository;
import com.viasoft.product.product.repository.ProductRepository;
import com.viasoft.product.shared.error.DuplicateResourceException;
import com.viasoft.product.shared.error.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock ProductRepository productRepository;
    @Mock CategoryRepository categoryRepository;
    @Mock ProductMapper productMapper;

    @InjectMocks ProductService service;

    @Test
    void shouldRejectDuplicateSkuOnCreate() {
        when(productRepository.existsBySku("SKU-1")).thenReturn(true);
        var dto = new ProductCreateDTO("Name","SKU-1",new BigDecimal("10.00"),5,null);
        assertThrows(DuplicateResourceException.class, () -> service.create(dto));
    }

    @Test
    void shouldUpdateCategoryAndFields() {
        var entity = Product.builder().id(1L).name("Old").price(new BigDecimal("1.00")).stock(1).build();
        when(productRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(Category.builder().id(2L).name("Café").build()));

        var dto = new ProductUpdateDTO("New", new BigDecimal("9.99"), 7, 2L);
        // mapper.update aplica campos simples
        doAnswer(inv -> {
            Product target = inv.getArgument(0);
            ProductUpdateDTO d = inv.getArgument(1);
            target.setName(d.name());
            target.setPrice(d.price());
            target.setStock(d.stock());
            return null;
        }).when(productMapper).update(any(Product.class), any(ProductUpdateDTO.class));

        assertDoesNotThrow(() -> service.update(1L, dto));
        assertEquals("New", entity.getName());
        assertEquals(7, entity.getStock());
        assertEquals("Café", entity.getCategory().getName());
    }

    @Test
    void getShouldThrowNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.get(99L));
    }
}
