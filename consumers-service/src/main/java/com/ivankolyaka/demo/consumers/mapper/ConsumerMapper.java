package com.ivankolyaka.demo.consumers.mapper;

import com.ivankolyaka.demo.consumers.dto.ConsumerDto;
import com.ivankolyaka.demo.consumers.dto.ConsumerResponseDto;
import com.ivankolyaka.demo.consumers.dto.CreateConsumerDto;
import com.ivankolyaka.demo.consumers.entity.Consumer;
import com.ivankolyaka.demo.consumers.entity.ProductCopy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * MapStruct маппер для конвертації між Entity та DTO
 */
@Mapper(componentModel = "spring")
public interface ConsumerMapper {

    /**
     * Конвертація Entity в повний DTO
     */
    @Mapping(source = "products", target = "productIds", qualifiedByName = "productsToIds")
    ConsumerDto toDto(Consumer consumer);

    /**
     * Конвертація Entity в DTO без опису (для відповіді Products Service)
     */
    ConsumerResponseDto toResponseDto(Consumer consumer);

    /**
     * Конвертація списку Entity в список ResponseDto
     */
    List<ConsumerResponseDto> toResponseDtoList(List<Consumer> consumers);

    /**
     * Конвертація списку Entity в список повних DTO
     */
    List<ConsumerDto> toDtoList(List<Consumer> consumers);

    /**
     * Створення Entity з CreateConsumerDto
     */
    @Mapping(target = "idConsumer", ignore = true)
    @Mapping(target = "products", ignore = true)
    Consumer toEntity(CreateConsumerDto dto);

    /**
     * Оновлення існуючого Entity з DTO
     */
    @Mapping(target = "idConsumer", ignore = true)
    @Mapping(target = "products", ignore = true)
    void updateEntityFromDto(ConsumerDto dto, @MappingTarget Consumer consumer);

    /**
     * Допоміжний метод для конвертації Set<ProductCopy> в Set<Long>
     * MapStruct використає цей метод для маппінгу products -> productIds
     */
    @Named("productsToIds")
    default Set<Long> productsToIds(Set<ProductCopy> products) {
        if (products == null) {
            return null;
        }
        return products.stream()
                .map(ProductCopy::getIdProduct)
                .collect(Collectors.toSet());
    }

    /**
     * Зворотній маппінг - з ID в ProductCopy (якщо потрібно)
     * Цей метод можна використати для маппінгу productIds -> products
     */
    @Named("idsToProducts")
    default Set<ProductCopy> idsToProducts(Set<Long> productIds) {
        if (productIds == null) {
            return null;
        }
        return productIds.stream()
                .map(id -> {
                    ProductCopy product = new ProductCopy();
                    product.setIdProduct(id);
                    return product;
                })
                .collect(Collectors.toSet());
    }
}

// ========== Альтернативний варіант з використанням абстрактного класу ==========
// Якщо потрібна більш складна логіка, можна використати абстрактний клас:

/*
package com.example.consumers.mapper;

import com.example.consumers.dto.ConsumerDto;
import com.example.consumers.dto.ConsumerResponseDto;
import com.example.consumers.dto.CreateConsumerDto;
import com.example.consumers.entity.Consumer;
import com.example.consumers.entity.ProductCopy;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public abstract class ConsumerMapper {

    @Autowired
    protected ProductCopyRepository productCopyRepository; // якщо потрібен доступ до репозиторію

    @Mapping(source = "products", target = "productIds", qualifiedByName = "productsToIds")
    public abstract ConsumerDto toDto(Consumer consumer);

    public abstract ConsumerResponseDto toResponseDto(Consumer consumer);

    public abstract List<ConsumerResponseDto> toResponseDtoList(List<Consumer> consumers);

    public abstract List<ConsumerDto> toDtoList(List<Consumer> consumers);

    @Mapping(target = "idConsumer", ignore = true)
    @Mapping(target = "products", ignore = true)
    public abstract Consumer toEntity(CreateConsumerDto dto);

    @Mapping(target = "idConsumer", ignore = true)
    @Mapping(target = "products", ignore = true)
    public abstract void updateEntityFromDto(ConsumerDto dto, @MappingTarget Consumer consumer);

    @Named("productsToIds")
    protected Set<Long> productsToIds(Set<ProductCopy> products) {
        if (products == null) {
            return null;
        }
        return products.stream()
            .map(ProductCopy::getIdProduct)
            .collect(Collectors.toSet());
    }

    @Named("idsToProducts")
    protected Set<ProductCopy> idsToProducts(Set<Long> productIds) {
        if (productIds == null) {
            return null;
        }
        // Можна завантажити продукти з репозиторію
        return productIds.stream()
            .map(id -> productCopyRepository.findById(id).orElse(null))
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
    }
}
*/