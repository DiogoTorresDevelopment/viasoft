package com.viasoft.product.product.service;

import com.viasoft.product.product.domain.Category;
import com.viasoft.product.product.domain.Product;
import com.viasoft.product.product.dto.ProductCreateDTO;
import com.viasoft.product.product.dto.ProductFilter;
import com.viasoft.product.product.dto.ProductResponseDTO;
import com.viasoft.product.product.dto.ProductUpdateDTO;
import com.viasoft.product.product.mapper.ProductMapper;
import com.viasoft.product.product.repository.CategoryRepository;
import com.viasoft.product.product.repository.ProductRepository;
import com.viasoft.product.product.repository.ProductSpecifications;
import com.viasoft.product.shared.error.DuplicateResourceException;
import com.viasoft.product.shared.error.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    public ProductResponseDTO create(ProductCreateDTO dto) {
        if (productRepository.existsBySku(dto.sku())) {
            throw new DuplicateResourceException("SKU já existente: " + dto.sku());
        }
        Product entity = productMapper.toEntity(dto);
        entity.setCategory(loadCategory(dto.categoryId()));
        entity = productRepository.save(entity);
        return productMapper.toDto(entity);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> search(ProductFilter filter, Pageable pageable) {
        Specification<Product> spec = Specification
            .where(ProductSpecifications.text(filter.q()))
            .and(ProductSpecifications.category(filter.categoryId()))
            .and(ProductSpecifications.priceBetween(filter.minPrice(), filter.maxPrice()));

        return productRepository.findAll(spec, pageable)
                .map(productMapper::toDto);
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO get(Long id) {
        Product p = find(id);
        return productMapper.toDto(p);
    }

    public ProductResponseDTO update(Long id, ProductUpdateDTO dto) {
        Product p = find(id);

        productMapper.update(p, dto);
        p.setCategory(loadCategory(dto.categoryId()));

        return productMapper.toDto(p);
    }

    public void delete(Long id) {
        Product p = find(id);
        productRepository.delete(p);
    }

    private Product find(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Produto " + id + " não encontrado"));
    }

    private Category loadCategory(Long categoryId) {
        if (categoryId == null) return null;
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Categoria " + categoryId + " não encontrada"));
    }
}
