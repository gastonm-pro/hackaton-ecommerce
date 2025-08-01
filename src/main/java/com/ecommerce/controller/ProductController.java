package com.ecommerce.controller;

import com.ecommerce.dto.ProductDTO;
import com.ecommerce.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
@Tag(name = "Productos", description = "Endpoints públicos para consulta de productos, búsqueda y filtrado")
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
    @Operation(
        summary = "Obtener todos los productos activos",
        description = "Devuelve una página de productos activos con paginación y ordenamiento"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de productos obtenida exitosamente")
    })
    @GetMapping
    public ResponseEntity<Page<ProductDTO>> getAllProducts(
            @Parameter(description = "Número de página (inicia en 0)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Cantidad de elementos por página") @RequestParam(defaultValue = "12") int size,
            @Parameter(description = "Campo para ordenar (name, price, createdAt)") @RequestParam(defaultValue = "name") String sortBy,
            @Parameter(description = "Dirección del ordenamiento (asc, desc)") @RequestParam(defaultValue = "asc") String sortDirection) {
        
        Page<ProductDTO> products = productService.findActiveProducts(page, size, sortBy, sortDirection);
        return ResponseEntity.ok(products);
    }
    
    @Operation(
        summary = "Obtener productos destacados",
        description = "Devuelve una página de productos marcados como destacados"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de productos destacados obtenida exitosamente")
    })
    @GetMapping("/featured")
    public ResponseEntity<Page<ProductDTO>> getFeaturedProducts(
            @Parameter(description = "Número de página (inicia en 0)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Cantidad de elementos por página") @RequestParam(defaultValue = "8") int size) {
        
        Page<ProductDTO> products = productService.findFeaturedProducts(page, size);
        return ResponseEntity.ok(products);
    }
    
    @Operation(
        summary = "Obtener productos por categoría",
        description = "Devuelve una página de productos filtrados por una categoría específica"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de productos por categoría obtenida exitosamente"),
        @ApiResponse(responseCode = "404", description = "Categoría no encontrada")
    })
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<ProductDTO>> getProductsByCategory(
            @Parameter(description = "ID de la categoría") @PathVariable Long categoryId,
            @Parameter(description = "Número de página (inicia en 0)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Cantidad de elementos por página") @RequestParam(defaultValue = "12") int size,
            @Parameter(description = "Campo para ordenar") @RequestParam(defaultValue = "name") String sortBy,
            @Parameter(description = "Dirección del ordenamiento") @RequestParam(defaultValue = "asc") String sortDirection) {
        
        Page<ProductDTO> products = productService.findProductsByCategory(categoryId, page, size, sortBy, sortDirection);
        return ResponseEntity.ok(products);
    }
    
    @Operation(
        summary = "Buscar productos",
        description = "Busca productos por nombre o descripción usando un término de búsqueda"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Búsqueda realizada exitosamente")
    })
    @GetMapping("/search")
    public ResponseEntity<Page<ProductDTO>> searchProducts(
            @Parameter(description = "Término de búsqueda") @RequestParam String q,
            @Parameter(description = "Número de página") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Elementos por página") @RequestParam(defaultValue = "12") int size) {
        
        Page<ProductDTO> products = productService.searchProducts(q, page, size);
        return ResponseEntity.ok(products);
    }
    
    @Operation(
        summary = "Filtrar productos",
        description = "Filtra productos por múltiples criterios: categoría, rango de precios y búsqueda de texto"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Filtrado realizado exitosamente")
    })
    @GetMapping("/filter")
    public ResponseEntity<Page<ProductDTO>> filterProducts(
            @Parameter(description = "ID de categoría (opcional)") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Precio mínimo") @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Precio máximo") @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(description = "Término de búsqueda") @RequestParam(required = false) String search,
            @Parameter(description = "Número de página") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Elementos por página") @RequestParam(defaultValue = "12") int size,
            @Parameter(description = "Campo para ordenar") @RequestParam(defaultValue = "name") String sortBy,
            @Parameter(description = "Dirección del ordenamiento") @RequestParam(defaultValue = "asc") String sortDirection) {
        
        Page<ProductDTO> products = productService.findProductsWithFilters(
            categoryId, minPrice, maxPrice, search, page, size, sortBy, sortDirection);
        return ResponseEntity.ok(products);
    }
    
    @Operation(
        summary = "Obtener productos con descuento",
        description = "Devuelve una página de productos que tienen descuentos aplicados"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de productos con descuento obtenida exitosamente")
    })
    @GetMapping("/discounted")
    public ResponseEntity<Page<ProductDTO>> getDiscountedProducts(
            @Parameter(description = "Número de página") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Elementos por página") @RequestParam(defaultValue = "12") int size) {
        
        Page<ProductDTO> products = productService.findDiscountedProducts(page, size);
        return ResponseEntity.ok(products);
    }
    
    @Operation(
        summary = "Obtener producto por ID",
        description = "Devuelve los detalles de un producto específico por su ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Producto encontrado", 
                    content = @Content(schema = @Schema(implementation = ProductDTO.class))),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(
            @Parameter(description = "ID del producto") @PathVariable Long id) {
        return productService.findById(id)
            .map(product -> ResponseEntity.ok(product))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @Operation(
        summary = "Obtener producto por SKU",
        description = "Devuelve los detalles de un producto específico por su código SKU"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Producto encontrado", 
                    content = @Content(schema = @Schema(implementation = ProductDTO.class))),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    @GetMapping("/sku/{sku}")
    public ResponseEntity<ProductDTO> getProductBySku(
            @Parameter(description = "Código SKU del producto") @PathVariable String sku) {
        return productService.findBySku(sku)
            .map(product -> ResponseEntity.ok(product))
            .orElse(ResponseEntity.notFound().build());
    }
    
    @Operation(
        summary = "Obtener productos populares",
        description = "Devuelve una lista de los productos más populares basado en ventas"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de productos populares obtenida exitosamente")
    })
    @GetMapping("/popular")
    public ResponseEntity<List<ProductDTO>> getPopularProducts(
            @Parameter(description = "Número máximo de productos a retornar") @RequestParam(defaultValue = "5") int limit) {
        
        List<ProductDTO> products = productService.getPopularProducts(limit);
        return ResponseEntity.ok(products);
    }
    
    @Operation(
        summary = "Obtener productos relacionados",
        description = "Devuelve una lista de productos relacionados basado en la categoría del producto especificado"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de productos relacionados obtenida exitosamente"),
        @ApiResponse(responseCode = "404", description = "Producto no encontrado")
    })
    @GetMapping("/{id}/related")
    public ResponseEntity<List<ProductDTO>> getRelatedProducts(
            @Parameter(description = "ID del producto de referencia") @PathVariable Long id,
            @Parameter(description = "Número máximo de productos relacionados") @RequestParam(defaultValue = "4") int limit) {
        
        List<ProductDTO> products = productService.getRelatedProducts(id, limit);
        return ResponseEntity.ok(products);
    }
}