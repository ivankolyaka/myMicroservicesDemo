package com.ivankolyaka.demo.products.mapper;

import com.ivankolyaka.demo.products.dto.CreateProductDto;
import com.ivankolyaka.demo.products.dto.ProductDto;
import com.ivankolyaka.demo.products.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * MapStruct маппер для конвертації між Entity та DTO.
 * MapStruct генерує реалізацію під час компіляції
 */
@Mapper(componentModel = "spring")
public interface ProductMapper {

    /**
     * Конвертація Entity в DTO
     * Автоматично мапить productType.productTypeName в productTypeName
     */
    @Mapping(source = "productType.productTypeName", target = "productTypeName")
    ProductDto toDto(Product product);

    /**
     * Конвертація списку Entity в список DTO
     */
    List<ProductDto> toDtoList(List<Product> products);

    /**
     * Конвертація DTO в Entity
     */
    @Mapping(target = "productType", ignore = true)
    Product toEntity(ProductDto dto);

    /**
     * Створення Entity з CreateProductDto
     */
    @Mapping(target = "idProduct", ignore = true)
    @Mapping(target = "productType", ignore = true)
    Product toEntity(CreateProductDto dto);

    /**
     * Оновлення існуючого Entity з DTO
     */
    @Mapping(target = "idProduct", ignore = true)
    @Mapping(target = "productType", ignore = true)
    void updateEntityFromDto(ProductDto dto, @MappingTarget Product product);
}
