package com.ivankolyaka.demo.consumers.mapper;

import com.ivankolyaka.demo.consumers.dto.ProductDto;
import com.ivankolyaka.demo.consumers.entity.ProductCopy;
import org.mapstruct.Mapper;

/**
 * MapStruct маппер для конвертації між ProductCopy та ProductDto
 */
@Mapper(componentModel = "spring")
public interface ProductMapper {

    /**
     * Конвертація DTO в Entity
     */
    ProductCopy toEntity(ProductDto dto);

    /**
     * Конвертація Entity в DTO
     */
    ProductDto toDto(ProductCopy entity);
}
