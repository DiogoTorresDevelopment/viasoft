package com.viasoft.product.product.web;

import com.viasoft.product.product.dto.CategoryCreateDTO;
import com.viasoft.product.product.dto.CategoryResponseDTO;
import com.viasoft.product.product.dto.CategoryUpdateDTO;
import com.viasoft.product.product.service.CategoryService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Categories")
public class CategoryController {

    private final CategoryService service;

    @Operation(summary = "Cria uma categoria")
    @PostMapping
    public ResponseEntity<CategoryResponseDTO> create(@Valid @RequestBody CategoryCreateDTO body) {
        CategoryResponseDTO dto = service.create(body);
        return ResponseEntity
                .created(URI.create("/api/categories/" + dto.id()))
                .body(dto);
    }

    @Operation(summary = "Lista categorias com filtro textual e paginação")
    @GetMapping
    public Page<CategoryResponseDTO> list(
            @Parameter(description = "Filtro por nome (contém, case-insensitive)")
            @RequestParam(required = false) String q,
            @ParameterObject
            @PageableDefault(size = 20, sort = "name") Pageable pageable
    ) {
        return service.list(q, pageable);
    }

    @Operation(summary = "Detalhe da categoria por ID")
    @GetMapping("/{id}")
    public CategoryResponseDTO get(@PathVariable Long id) {
        return service.get(id);
    }

    @Operation(summary = "Atualiza uma categoria por ID")
    @PutMapping("/{id}")
    public CategoryResponseDTO update(@PathVariable Long id, @Valid @RequestBody CategoryUpdateDTO body) {
        return service.update(id, body);
    }

    @Operation(summary = "Exclui uma categoria por ID")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
