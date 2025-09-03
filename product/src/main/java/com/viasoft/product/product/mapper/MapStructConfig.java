package com.viasoft.product.product.mapper;

import org.mapstruct.Builder;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.MapperConfig;
import org.mapstruct.ReportingPolicy;

/**
 * Configuração comum para todos os mappers MapStruct.
 * - componentModel spring para injeção
 * - injectionStrategy constructor
 * - IGNORE para não quebrar com campos extras
 * - disableBuilder: MapStruct usa setters em vez do Lombok Builder
 */
@MapperConfig(
    componentModel = "spring",
    injectionStrategy = InjectionStrategy.CONSTRUCTOR,
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    builder = @Builder(disableBuilder = true)
)
public interface MapStructConfig {}
