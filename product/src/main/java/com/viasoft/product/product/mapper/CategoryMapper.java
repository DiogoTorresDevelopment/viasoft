package com.viasoft.product.product.mapper;

import com.viasoft.product.product.domain.Category;
import com.viasoft.product.product.dto.CategoryCreateDTO;
import com.viasoft.product.product.dto.CategoryResponseDTO;
import com.viasoft.product.product.dto.CategoryUpdateDTO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;


@Mapper(config = MapStructConfig.class)
public interface CategoryMapper {

    CategoryResponseDTO toDto(Category entity);

    Category toEntity(CategoryCreateDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void update(@MappingTarget Category target, CategoryUpdateDTO dto);
}
