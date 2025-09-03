package com.viasoft.product.product.mapper;

import com.viasoft.product.product.domain.Product;
import com.viasoft.product.product.dto.ProductCreateDTO;
import com.viasoft.product.product.dto.ProductResponseDTO;
import com.viasoft.product.product.dto.ProductUpdateDTO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/** Mapper para Product. */
@Mapper(config = MapStructConfig.class)
public interface ProductMapper {

    // Entity -> DTO (aplana dados da Category)
    @Mapping(source = "category.id",   target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    ProductResponseDTO toDto(Product entity);

    // DTO Create -> Entity (Category será carregada e setada no Service)
    @Mapping(target = "id",        ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "category",  ignore = true)
    Product toEntity(ProductCreateDTO dto);

    // Update parcial (ignora nulos). Category também é setada no Service.
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "category", ignore = true)
    void update(@MappingTarget Product target, ProductUpdateDTO dto);
}
