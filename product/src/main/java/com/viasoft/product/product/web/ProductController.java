package com.viasoft.product.product.web;

import com.viasoft.product.product.dto.ProductCreateDTO;
import com.viasoft.product.product.dto.ProductFilter;
import com.viasoft.product.product.dto.ProductResponseDTO;
import com.viasoft.product.product.dto.ProductUpdateDTO;
import com.viasoft.product.product.service.ProductService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products")
public class ProductController {

    private final ProductService service;

    @Operation(summary = "Cria um produto")
    @PostMapping
    public ResponseEntity<ProductResponseDTO> create(@Valid @RequestBody ProductCreateDTO body) {
        ProductResponseDTO dto = service.create(body);
        return ResponseEntity
                .created(URI.create("/api/products/" + dto.id()))
                .body(dto);
    }

    @Operation(summary = "Lista produtos com filtros e paginação")
    @GetMapping
    public Page<ProductResponseDTO> list(
            @Parameter(description = "Texto para busca em name/sku")
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @ParameterObject
            @PageableDefault(size = 20, sort = "name") Pageable pageable
    ) {
        ProductFilter filter = new ProductFilter(q, categoryId, minPrice, maxPrice);
        return service.search(filter, pageable);
    }

    @Operation(summary = "Detalhe do produto por ID")
    @GetMapping("/{id}")
    public ProductResponseDTO get(@PathVariable Long id) {
        return service.get(id);
    }

    @Operation(summary = "Atualiza um produto por ID")
    @PutMapping("/{id}")
    public ProductResponseDTO update(@PathVariable Long id, @Valid @RequestBody ProductUpdateDTO body) {
        return service.update(id, body);
    }

    @Operation(summary = "Exclui um produto por ID")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
