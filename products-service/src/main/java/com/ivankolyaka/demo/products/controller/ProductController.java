package com.ivankolyaka.demo.products.controller;

import com.ivankolyaka.demo.products.client.ConsumersServiceClient;
import com.ivankolyaka.demo.products.dto.ConsumerDto;
import com.ivankolyaka.demo.products.dto.CreateProductDto;
import com.ivankolyaka.demo.products.dto.ProductDto;
import com.ivankolyaka.demo.products.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * REST контролер для управління продуктами.
 * Реалізує CRUD операції з контролем доступу на основі ролей
 */
@RestController
@RequestMapping("/")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Products", description = "API для управління продуктами")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

    private final ProductService productService;
    private final ConsumersServiceClient consumersServiceClient;
    private WebClient webClient;

    @Operation(summary = "Отримати демонстраційну інформацію",
               description = "Повертає інформацію про поточного користувача та його ролі")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Інформація успішно отримана",
                    content = @Content(mediaType = "text/plain", schema = @Schema(type = "string")))
    })
    @PreAuthorize("hasAnyRole('wrk_role', 'mngr_role')")
    @GetMapping("/getDemoInfo")
    public String getDemoInfo() {
        SecurityContext context = SecurityContextHolder.getContext();
        Authentication authentication = context.getAuthentication();
        //return "dssdcsdcds";
        return "Principal: " + authentication.getPrincipal() + " * Credentials: " + authentication.getCredentials() +" * Scopes: " + authentication.getAuthorities();
    }

    @Operation(summary = "Отримати демонстраційну інформацію від Consumer Service",
               description = "Демонструє міжсервісну комунікацію")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Інформація успішно отримана")
    })
    @PreAuthorize("hasAuthority('mngr_role')")
    @GetMapping("/getDemoInfoFromConsumer")
    public String getInfoFromConsumer() {
        String demoInfo = webClient
                .get()
                .uri("http://consumers-service/api/consumers/getDemoInfo")
                .retrieve()
                .bodyToMono(String.class)
                .block();

        return "DemoInfo from Consumer throw Product: " + demoInfo;
    }

    /**
     * Отримання всіх продуктів
     * Доступно для користувачів з ролями wrk_role та mngr_role
     */
    @Operation(summary = "Отримати всі продукти",
               description = "Повертає список всіх доступних продуктів")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Список продуктів успішно отримано",
                    content = @Content(mediaType = "application/json",
                                     schema = @Schema(implementation = ProductDto.class))),
        @ApiResponse(responseCode = "403", description = "Доступ заборонено")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('wrk_role', 'mngr_role')")
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        log.info("REST request to get all products");
        List<ProductDto> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * Отримання продукту за ID
     * Доступно для користувачів з ролями wrk_role та mngr_role
     */
    @Operation(summary = "Отримати продукт за ID",
               description = "Повертає детальну інформацію про продукт за його унікальним ідентифікатором")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Продукт знайдено",
                    content = @Content(mediaType = "application/json",
                                     schema = @Schema(implementation = ProductDto.class))),
        @ApiResponse(responseCode = "404", description = "Продукт не знайдено"),
        @ApiResponse(responseCode = "403", description = "Доступ заборонено")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('wrk_role', 'mngr_role')")
    public ResponseEntity<ProductDto> getProductById(
            @Parameter(description = "Унікальний ідентифікатор продукту", required = true)
            @PathVariable("id") Long id) {
        log.info("REST request to get product: {}", id);
        ProductDto product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    /**
     * Створення нового продукту
     * Доступно тільки для користувачів з роллю mngr_role
     */
    @Operation(summary = "Створити новий продукт",
               description = "Створює новий продукт у системі. Доступно лише менеджерам.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Продукт успішно створено",
                    content = @Content(mediaType = "application/json",
                                     schema = @Schema(implementation = ProductDto.class))),
        @ApiResponse(responseCode = "400", description = "Некоректні дані для створення продукту"),
        @ApiResponse(responseCode = "403", description = "Доступ заборонено")
    })
    @PostMapping
    @PreAuthorize("hasRole('mngr_role')")
    public ResponseEntity<ProductDto> createProduct(
            @Parameter(description = "Дані для створення нового продукту", required = true)
            @Valid @RequestBody CreateProductDto createDto) {
        log.info("REST request to create product: {}", createDto.getProductName());
        ProductDto createdProduct = productService.createProduct(createDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
    }

    /**
     * Оновлення існуючого продукту
     * Доступно тільки для користувачів з роллю mngr_role
     */
    @Operation(summary = "Оновити продукт",
               description = "Оновлює існуючий продукт у системі. Доступно лише менеджерам.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Продукт успішно оновлено",
                    content = @Content(mediaType = "application/json",
                                     schema = @Schema(implementation = ProductDto.class))),
        @ApiResponse(responseCode = "404", description = "Продукт не знайдено"),
        @ApiResponse(responseCode = "400", description = "Некоректні дані для оновлення"),
        @ApiResponse(responseCode = "403", description = "Доступ заборонено")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('mngr_role')")
    public ResponseEntity<ProductDto> updateProduct(
            @Parameter(description = "Унікальний ідентифікатор продукту для о��овлення", required = true)
            @PathVariable("id") Long id,
            @Parameter(description = "Оновлені дані продукту", required = true)
            @Valid @RequestBody ProductDto updateDto) {
        log.info("REST request to update product: {}", id);
        ProductDto updatedProduct = productService.updateProduct(id, updateDto);
        return ResponseEntity.ok(updatedProduct);
    }

    /**
     * Видалення продукту
     * Доступно тільки для користувачів з роллю mngr_role
     */
    @Operation(summary = "Видалити продукт",
               description = "Видаляє продукт з системи. Доступно лише менеджерам.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Продукт успішно видалено"),
        @ApiResponse(responseCode = "404", description = "Продукт не знайдено"),
        @ApiResponse(responseCode = "403", description = "Доступ заборонено")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('mngr_role')")
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "Унікальний ідентифікатор продукту для видалення", required = true)
            @PathVariable("id") Long id) {
        log.info("REST request to delete product: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Отримання продуктів за типом
     * Доступно для користувачів з ролями wrk_role та mngr_role
     */
    @Operation(summary = "Отримати продукти за типом",
               description = "Повертає список продуктів відповідного типу")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Список продуктів успішно отримано",
                    content = @Content(mediaType = "application/json",
                                     schema = @Schema(implementation = ProductDto.class))),
        @ApiResponse(responseCode = "403", description = "Доступ заборонено")
    })
    @GetMapping("/by-type/{typeId}")
    @PreAuthorize("hasAnyRole('wrk_role', 'mngr_role')")
    public ResponseEntity<List<ProductDto>> getProductsByType(
            @Parameter(description = "Унікальний ідентифікатор типу продукту", required = true)
            @PathVariable("typeId") Long typeId) {
        log.info("REST request to get products by type: {}", typeId);
        List<ProductDto> products = productService.getProductsByType(typeId);
        return ResponseEntity.ok(products);
    }

    /**
     * Отримання споживачів для конкретного продукту
     * Доступно для користувачів з ролями wrk_role та mngr_role
     */
    @Operation(summary = "Отримати споживачів продукту",
               description = "Повертає список споживачів, які використовують конкретний продукт")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Список споживачів успішно отримано",
                    content = @Content(mediaType = "application/json",
                                     schema = @Schema(implementation = ConsumerDto.class))),
        @ApiResponse(responseCode = "404", description = "Продукт не знайдено"),
        @ApiResponse(responseCode = "403", description = "Доступ заборонено")
    })
    @GetMapping("/{idProduct}/consumers")
    @PreAuthorize("hasAnyRole('wrk_role', 'mngr_role')")
    public ResponseEntity<List<ConsumerDto>> getConsumersByProductId(
            @Parameter(description = "Унікальний ідентифікатор продукту", required = true)
            @PathVariable("idProduct") Long idProduct) {
        log.info("REST request to get consumers for product: {}", idProduct);

        // Спочатку перевіряємо, чи існує продукт
        productService.getProductById(idProduct);

        // Отримуємо с��оживачів через Feign клієнт
        List<ConsumerDto> consumers = consumersServiceClient.getConsumersByProductId(idProduct);
        return ResponseEntity.ok(consumers);
    }
}
