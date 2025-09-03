package com.viasoft.product.product.service;

import com.viasoft.product.product.domain.Category;
import com.viasoft.product.product.dto.CategoryCreateDTO;
import com.viasoft.product.product.dto.CategoryResponseDTO;
import com.viasoft.product.product.dto.CategoryUpdateDTO;
import com.viasoft.product.product.mapper.CategoryMapper;
import com.viasoft.product.product.repository.CategoryRepository;
import com.viasoft.product.shared.error.DuplicateResourceException;
import com.viasoft.product.shared.error.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryResponseDTO create(CategoryCreateDTO dto) {
        if (categoryRepository.existsByNameIgnoreCase(dto.name())) {
            throw new DuplicateResourceException("Categoria já existente: " + dto.name());
        }
        Category c = categoryMapper.toEntity(dto);
        c = categoryRepository.save(c);
        return categoryMapper.toDto(c);
    }

    @Transactional(readOnly = true)
    public Page<CategoryResponseDTO> list(String q, Pageable pageable) {
        if (q == null || q.isBlank()) {
            return categoryRepository.findAll(pageable).map(categoryMapper::toDto);
        }
        ExampleMatcher matcher = ExampleMatcher.matching()
                .withIgnoreNullValues()
                .withMatcher("name", m -> m.contains().ignoreCase());
        Category probe = new Category();
        probe.setName(q);
        Example<Category> example = Example.of(probe, matcher);
        return categoryRepository.findAll(example, pageable).map(categoryMapper::toDto);
    }

    @Transactional(readOnly = true)
    public CategoryResponseDTO get(Long id) {
        Category c = find(id);
        return categoryMapper.toDto(c);
    }

    public CategoryResponseDTO update(Long id, CategoryUpdateDTO dto) {
        Category c = find(id);

        // valida duplicidade se está trocando o nome
        if (dto.name() != null && !dto.name().equalsIgnoreCase(c.getName())
                && categoryRepository.existsByNameIgnoreCase(dto.name())) {
            throw new DuplicateResourceException("Categoria já existente: " + dto.name());
        }

        categoryMapper.update(c, dto);
        return categoryMapper.toDto(c);
    }

    public void delete(Long id) {
        Category c = find(id);
        try {
            categoryRepository.delete(c);
        } catch (DataIntegrityViolationException e) {
            // Em caso de FK (products.category_id) — retorno 409 é coerente via handler
            throw new com.viasoft.product.shared.error.ConflictException(
                    "Não é possível excluir a categoria " + id + " pois existem produtos vinculados");
        }
    }

    // --------- helpers ---------

    private Category find(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoria " + id + " não encontrada"));
    }
}
