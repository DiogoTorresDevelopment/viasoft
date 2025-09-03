package com.viasoft.product.product.service;

import com.viasoft.product.product.domain.Category;
import com.viasoft.product.product.dto.CategoryCreateDTO;
import com.viasoft.product.product.dto.CategoryUpdateDTO;
import com.viasoft.product.product.mapper.CategoryMapper;
import com.viasoft.product.product.repository.*;
import com.viasoft.product.shared.error.DuplicateResourceException;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoryServiceTest {

    @Mock CategoryRepository repo;
    @Mock CategoryMapper mapper;
    @InjectMocks CategoryService service;

    @Test
    void shouldRejectDuplicateName() {
        MockitoAnnotations.openMocks(this);
        when(repo.existsByNameIgnoreCase("Café")).thenReturn(true);
        assertThrows(DuplicateResourceException.class,
                () -> service.create(new CategoryCreateDTO("Café")));
    }

    @Test
    void shouldUpdateName() {
        MockitoAnnotations.openMocks(this);
        var cat = Category.builder().id(1L).name("Old").build();
        when(repo.findById(1L)).thenReturn(java.util.Optional.of(cat));
        when(repo.existsByNameIgnoreCase("New")).thenReturn(false);
        doAnswer(inv -> {
            Category target = inv.getArgument(0);
            CategoryUpdateDTO dto = inv.getArgument(1);
            target.setName(dto.name());
            return null;
        }).when(mapper).update(any(Category.class), any(CategoryUpdateDTO.class));

        service.update(1L, new CategoryUpdateDTO("New"));
        assertEquals("New", cat.getName());
    }
}
